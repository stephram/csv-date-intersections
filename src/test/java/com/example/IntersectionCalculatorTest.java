package com.example;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class IntersectionCalculatorTest {

    private static DateRange range(String start, String end) {
        return new DateRange(LocalDate.parse(start), LocalDate.parse(end));
    }

    // --- merge() tests ---

    @Test
    void merge_emptyList_returnsEmpty() {
        assertTrue(IntersectionCalculator.merge(Collections.emptyList()).isEmpty());
    }

    @Test
    void merge_nonOverlapping_unchanged() {
        List<DateRange> input = Arrays.asList(
                range("2024-01-01", "2024-01-10"),
                range("2024-02-01", "2024-02-28"));
        List<DateRange> result = IntersectionCalculator.merge(input);
        assertEquals(2, result.size());
    }

    @Test
    void merge_overlapping_combinedIntoOne() {
        List<DateRange> input = Arrays.asList(
                range("2024-01-01", "2024-01-20"),
                range("2024-01-15", "2024-01-31"));
        List<DateRange> result = IntersectionCalculator.merge(input);
        assertEquals(1, result.size());
        assertEquals(LocalDate.parse("2024-01-01"), result.get(0).getStart());
        assertEquals(LocalDate.parse("2024-01-31"), result.get(0).getEnd());
    }

    @Test
    void merge_adjacent_combinedIntoOne() {
        // Jan 10 and Jan 11 are adjacent — should be merged
        List<DateRange> input = Arrays.asList(
                range("2024-01-01", "2024-01-10"),
                range("2024-01-11", "2024-01-20"));
        List<DateRange> result = IntersectionCalculator.merge(input);
        assertEquals(1, result.size());
    }

    // --- calculate() tests ---

    @Test
    void calculate_noOverlap_returnsZero() {
        List<DateRange> a = Collections.singletonList(range("2024-01-01", "2024-01-31"));
        List<DateRange> b = Collections.singletonList(range("2024-03-01", "2024-03-31"));
        assertEquals(0, IntersectionCalculator.calculate(a, b));
    }

    @Test
    void calculate_identicalRanges_returnsFullCount() {
        List<DateRange> a = Collections.singletonList(range("2024-01-01", "2024-01-10"));
        List<DateRange> b = Collections.singletonList(range("2024-01-01", "2024-01-10"));
        assertEquals(10, IntersectionCalculator.calculate(a, b));
    }

    @Test
    void calculate_partialOverlap() {
        // A: Jan 1–20, B: Jan 15–31  →  overlap Jan 15–20 = 6 days
        List<DateRange> a = Collections.singletonList(range("2024-01-01", "2024-01-20"));
        List<DateRange> b = Collections.singletonList(range("2024-01-15", "2024-01-31"));
        assertEquals(6, IntersectionCalculator.calculate(a, b));
    }

    @Test
    void calculate_singleDayOverlap() {
        List<DateRange> a = Collections.singletonList(range("2024-01-01", "2024-01-15"));
        List<DateRange> b = Collections.singletonList(range("2024-01-15", "2024-01-31"));
        assertEquals(1, IntersectionCalculator.calculate(a, b));
    }

    @Test
    void calculate_multipleRangesEachFile() {
        // A: Jan 1–10, Mar 1–15
        // B: Jan 5–20, Mar 10–31
        // Overlaps: Jan 5–10 (6 days) + Mar 10–15 (6 days) = 12 days
        List<DateRange> a = Arrays.asList(
                range("2024-01-01", "2024-01-10"),
                range("2024-03-01", "2024-03-15"));
        List<DateRange> b = Arrays.asList(
                range("2024-01-05", "2024-01-20"),
                range("2024-03-10", "2024-03-31"));
        assertEquals(12, IntersectionCalculator.calculate(a, b));
    }

    @Test
    void calculate_overlappingRangesInSameFile_notDoubleCounted() {
        // A has two overlapping ranges that together cover Jan 1–20
        // B covers Jan 10–15 (6 days)
        // Overlap should be 6, not 12
        List<DateRange> a = Arrays.asList(
                range("2024-01-01", "2024-01-15"),
                range("2024-01-10", "2024-01-20"));
        List<DateRange> b = Collections.singletonList(range("2024-01-10", "2024-01-15"));
        assertEquals(6, IntersectionCalculator.calculate(a, b));
    }

    @Test
    void calculate_emptyListA_returnsZero() {
        List<DateRange> b = Collections.singletonList(range("2024-01-01", "2024-01-31"));
        assertEquals(0, IntersectionCalculator.calculate(Collections.emptyList(), b));
    }

    @Test
    void calculate_emptyListB_returnsZero() {
        List<DateRange> a = Collections.singletonList(range("2024-01-01", "2024-01-31"));
        assertEquals(0, IntersectionCalculator.calculate(a, Collections.emptyList()));
    }
}
