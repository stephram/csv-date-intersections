package com.example;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Represents a contiguous range of dates, inclusive on both ends.
 */
public class DateRange implements Comparable<DateRange> {

    private final LocalDate start;
    private final LocalDate end;

    public DateRange(LocalDate start, LocalDate end) {
        if (start == null || end == null) {
            throw new IllegalArgumentException("Start and end dates must not be null");
        }
        if (start.isAfter(end)) {
            throw new IllegalArgumentException(
                    "Start date " + start + " must not be after end date " + end);
        }
        this.start = start;
        this.end = end;
    }

    public LocalDate getStart() {
        return start;
    }

    public LocalDate getEnd() {
        return end;
    }

    /**
     * Returns the number of days in this range (inclusive of both endpoints).
     */
    public long dayCount() {
        return ChronoUnit.DAYS.between(start, end) + 1;
    }

    /**
     * Returns the intersection of this range with another, or null if they do not overlap.
     */
    public DateRange intersect(DateRange other) {
        LocalDate overlapStart = start.isAfter(other.start) ? start : other.start;
        LocalDate overlapEnd = end.isBefore(other.end) ? end : other.end;
        if (overlapStart.isAfter(overlapEnd)) {
            return null;
        }
        return new DateRange(overlapStart, overlapEnd);
    }

    @Override
    public int compareTo(DateRange other) {
        int cmp = start.compareTo(other.start);
        return cmp != 0 ? cmp : end.compareTo(other.end);
    }

    @Override
    public String toString() {
        return "[" + start + ", " + end + "]";
    }
}
