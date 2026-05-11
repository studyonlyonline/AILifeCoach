package org.humanclone.ai.life_manager.summary.domain;

import java.time.Clock;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.TemporalAdjusters;
import java.util.Objects;

/**
 * Value object encapsulating a date-time range for thought summarization queries.
 * Immutable — created via static factory methods.
 */
public final class TimePeriod {

    private static final LocalTime START_OF_DAY = LocalTime.of(0, 0, 0);
    private static final LocalTime END_OF_DAY = LocalTime.of(23, 59, 59);

    private final LocalDateTime start;
    private final LocalDateTime end;

    private TimePeriod(LocalDateTime start, LocalDateTime end) {
        this.start = start;
        this.end = end;
    }

    /**
     * Creates a TimePeriod representing the current UTC day (00:00:00 – 23:59:59).
     */
    public static TimePeriod today() {
        return today(Clock.systemUTC());
    }

    /**
     * Creates a TimePeriod representing the current UTC day using the provided clock.
     * Visible for testing.
     */
    public static TimePeriod today(Clock clock) {
        LocalDate today = LocalDate.now(clock);
        return new TimePeriod(
                today.atTime(START_OF_DAY),
                today.atTime(END_OF_DAY)
        );
    }

    /**
     * Creates a TimePeriod representing the current UTC week
     * (Monday 00:00:00 – Sunday 23:59:59).
     */
    public static TimePeriod thisWeek() {
        return thisWeek(Clock.systemUTC());
    }

    /**
     * Creates a TimePeriod representing the current UTC week using the provided clock.
     * Visible for testing.
     */
    public static TimePeriod thisWeek(Clock clock) {
        LocalDate today = LocalDate.now(clock);
        LocalDate monday = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        LocalDate sunday = today.with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY));
        return new TimePeriod(
                monday.atTime(START_OF_DAY),
                sunday.atTime(END_OF_DAY)
        );
    }

    /**
     * Creates a TimePeriod representing the current UTC month
     * (first day 00:00:00 – last day 23:59:59).
     */
    public static TimePeriod thisMonth() {
        return thisMonth(Clock.systemUTC());
    }

    /**
     * Creates a TimePeriod representing the current UTC month using the provided clock.
     * Visible for testing.
     */
    public static TimePeriod thisMonth(Clock clock) {
        LocalDate today = LocalDate.now(clock);
        LocalDate firstDay = today.with(TemporalAdjusters.firstDayOfMonth());
        LocalDate lastDay = today.with(TemporalAdjusters.lastDayOfMonth());
        return new TimePeriod(
                firstDay.atTime(START_OF_DAY),
                lastDay.atTime(END_OF_DAY)
        );
    }

    /**
     * Creates a TimePeriod for a custom date range.
     * Start date is at 00:00:00, end date is at 23:59:59.
     *
     * @throws IllegalArgumentException if start is after end
     */
    public static TimePeriod custom(LocalDate start, LocalDate end) {
        if (start.isAfter(end)) {
            throw new IllegalArgumentException(
                    "Start date must be before or equal to end date. Got start=" + start + ", end=" + end);
        }
        return new TimePeriod(
                start.atTime(START_OF_DAY),
                end.atTime(END_OF_DAY)
        );
    }

    /**
     * Resolves a period string to the appropriate TimePeriod.
     * Recognized values: "today", "this_week", "this_month".
     *
     * @throws IllegalArgumentException for unrecognized period values
     */
    public static TimePeriod fromPeriodString(String period) {
        return fromPeriodString(period, Clock.systemUTC());
    }

    /**
     * Resolves a period string to the appropriate TimePeriod using the provided clock.
     * Visible for testing.
     *
     * @throws IllegalArgumentException for unrecognized period values
     */
    public static TimePeriod fromPeriodString(String period, Clock clock) {
        return switch (period) {
            case "today" -> today(clock);
            case "this_week" -> thisWeek(clock);
            case "this_month" -> thisMonth(clock);
            default -> throw new IllegalArgumentException(
                    "Invalid period. Valid options are: today, this_week, this_month");
        };
    }

    public LocalDateTime getStart() {
        return start;
    }

    public LocalDateTime getEnd() {
        return end;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof TimePeriod that)) return false;
        return Objects.equals(start, that.start) && Objects.equals(end, that.end);
    }

    @Override
    public int hashCode() {
        return Objects.hash(start, end);
    }

    @Override
    public String toString() {
        return "TimePeriod{start=" + start + ", end=" + end + "}";
    }
}
