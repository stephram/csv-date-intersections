package com.example;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Parses a CSV file into a list of {@link DateRange} objects.
 *
 * <p>Expected CSV format — one range per line, two columns, no header required:
 * <pre>
 *   2024-01-01,2024-01-15
 *   2024-03-10,2024-04-05
 * </pre>
 *
 * <p>An optional single-row header is skipped automatically if the first column
 * cannot be parsed as a date. Blank lines and lines starting with {@code #} are
 * ignored. Dates must be in {@code yyyy-MM-dd} format.
 */
public class CsvParser {

    //private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ISO_LOCAL_DATE;
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private CsvParser() {}

    public static List<DateRange> parse(Path filePath) throws IOException {
        try (InputStream in = Files.newInputStream(filePath)) {
            return parse(in, filePath.toString());
        }
    }

    public static List<DateRange> parse(InputStream in, String sourceName) throws IOException {
        List<DateRange> ranges = new ArrayList<>();
        int lineNumber = 0;

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(in, StandardCharsets.UTF_8))) {

            String line;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                line = line.trim();

                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }

                String[] parts = line.split(",", -1);
                if (parts.length < 2) {
                    throw new CsvParseException(sourceName, lineNumber,
                            "expected at least 2 comma-separated columns, got: " + line);
                }

                String rawStart = parts[0].trim();
                String rawEnd = parts[1].trim();

                // Skip a header row whose first cell is not a date
                if (lineNumber == 1 && !looksLikeDate(rawStart)) {
                    continue;
                }

                LocalDate startDate;
                LocalDate endDate;

                try {
                    startDate = parseDate(rawStart, sourceName, lineNumber, "start");
                }
                catch (DateTimeParseException e) {
                    throw new CsvParseException(sourceName, lineNumber, e.getMessage());
                }

                try {
                    endDate = parseDate(rawEnd, sourceName, lineNumber, "end");
                }
                catch (DateTimeParseException e) {
                    throw new CsvParseException(sourceName, lineNumber, e.getMessage());
                }

                try {
                    ranges.add(new DateRange(startDate, endDate));
                } catch (IllegalArgumentException e) {
                    throw new CsvParseException(sourceName, lineNumber, e.getMessage());
                }
            }
        }

        return ranges;
    }

    private static LocalDate parseDate(String value, String source, int line, String field) {
        try {
            return LocalDate.parse(value, DATE_FORMAT);
        } catch (DateTimeParseException e) {
            throw new CsvParseException(source, line,
                    "invalid " + field + " date '" + value + "' — expected yyyy-MM-dd");
        }
    }

    private static boolean looksLikeDate(String value) {
        try {
            LocalDate.parse(value, DATE_FORMAT);
            return true;
        } catch (DateTimeParseException e) {
            return false;
        }
    }

    /** Thrown when a CSV line cannot be parsed into a valid date range. */
    public static class CsvParseException extends RuntimeException {
        public CsvParseException(String source, int line, String message) {
            super(source + " (line " + line + "): " + message);
        }
    }
}
