package com.example;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

/**
 * Entry point for the date-range intersection tool.
 *
 * <p>Usage:
 * <pre>
 *   java -jar date-range-intersections.jar &lt;file1.csv&gt; &lt;file2.csv&gt;
 * </pre>
 *
 * <p>Each CSV file must contain one date range per line with two
 * {@code yyyy-MM-dd} columns:
 * <pre>
 *   2024-01-01,2024-01-31
 *   2024-03-15,2024-04-10
 * </pre>
 *
 * <p>An optional header row is skipped automatically. Blank lines and lines
 * beginning with {@code #} are ignored.
 */
public class Main {

    public static void main(String[] args) {
        if (args.length != 2) {
            System.err.println("Usage: date-range-intersections <file1.csv> <file2.csv>");
            System.exit(1);
        }

        Path path1 = Paths.get(args[0]);
        Path path2 = Paths.get(args[1]);

        validateFile(path1);
        validateFile(path2);

        try {
            List<DateRange> ranges1 = CsvParser.parse(path1);
            List<DateRange> ranges2 = CsvParser.parse(path2);

            System.out.println("File 1: " + path1.getFileName() +
                    " — " + ranges1.size() + " range(s)");
            System.out.println("File 2: " + path2.getFileName() +
                    " — " + ranges2.size() + " range(s)");
            System.out.println();

            long overlappingDays = IntersectionCalculator.calculate(ranges1, ranges2);

            System.out.println("Overlapping days: " + overlappingDays);

        } catch (CsvParser.CsvParseException e) {
            System.err.println("Parse error: " + e.getMessage());
            System.exit(2);
        } catch (IOException e) {
            System.err.println("I/O error: " + e.getMessage());
            System.exit(2);
        }
    }

    private static void validateFile(Path path) {
        if (!Files.exists(path)) {
            System.err.println("File not found: " + path);
            System.exit(1);
        }
        if (!Files.isReadable(path)) {
            System.err.println("File not readable: " + path);
            System.exit(1);
        }
    }
}
