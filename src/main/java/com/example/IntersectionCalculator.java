package com.example;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Calculates the total number of days that are covered by date ranges in
 * <em>both</em> input lists.
 *
 * <p>Algorithm:
 * <ol>
 *   <li>Merge overlapping/adjacent ranges within each list so each list
 *       contains only non-overlapping, sorted intervals.</li>
 *   <li>Walk both merged lists with two pointers, collecting pairwise
 *       intersections.</li>
 *   <li>Sum the day counts of all intersections.</li>
 * </ol>
 *
 * <p>This correctly handles ranges that overlap <em>within</em> the same file
 * without double-counting those days.
 */
public class IntersectionCalculator {

    private IntersectionCalculator() {}

    /**
     * Returns the total number of days that fall within at least one range in
     * {@code listA} <strong>and</strong> at least one range in {@code listB}.
     */
    public static long calculate(List<DateRange> listA, List<DateRange> listB) {
        List<DateRange> mergedA = merge(listA);
        List<DateRange> mergedB = merge(listB);

        long total = 0;
        int i = 0;
        int j = 0;

        while (i < mergedA.size() && j < mergedB.size()) {
            DateRange a = mergedA.get(i);
            DateRange b = mergedB.get(j);

            DateRange overlap = a.intersect(b);
            if (overlap != null) {
                total += overlap.dayCount();
            }

            // Advance the pointer whose interval ends first
            if (a.getEnd().isBefore(b.getEnd())) {
                i++;
            } else {
                j++;
            }
        }

        return total;
    }

    /**
     * Merges a list of (potentially overlapping or adjacent) date ranges into a
     * sorted list of non-overlapping ranges.
     */
    static List<DateRange> merge(List<DateRange> ranges) {
        if (ranges.isEmpty()) {
            return Collections.emptyList();
        }

        List<DateRange> sorted = new ArrayList<>(ranges);
        Collections.sort(sorted);

        List<DateRange> merged = new ArrayList<>();
        DateRange current = sorted.get(0);

        for (int i = 1; i < sorted.size(); i++) {
            DateRange next = sorted.get(i);
            // Ranges overlap or are adjacent (end + 1 day == start)
            if (!next.getStart().isAfter(current.getEnd().plusDays(1))) {
                // Extend current to cover both
                if (next.getEnd().isAfter(current.getEnd())) {
                    current = new DateRange(current.getStart(), next.getEnd());
                }
            } else {
                merged.add(current);
                current = next;
            }
        }

        merged.add(current);
        return merged;
    }
}
