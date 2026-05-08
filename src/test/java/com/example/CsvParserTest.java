package com.example;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CsvParserTest {

    private List<DateRange> parse(String csv) throws IOException {
        ByteArrayInputStream in =
                new ByteArrayInputStream(csv.getBytes(StandardCharsets.UTF_8));
        return CsvParser.parse(in, "<test>");
    }

    @Test
    void parse_basicTwoRanges() throws IOException {
        List<DateRange> result = parse("2024-01-01,2024-01-31\n2024-03-01,2024-03-15\n");
        assertEquals(2, result.size());
        assertEquals(LocalDate.parse("2024-01-01"), result.get(0).getStart());
        assertEquals(LocalDate.parse("2024-01-31"), result.get(0).getEnd());
    }

    @Test
    void parse_headerRowSkipped() throws IOException {
        List<DateRange> result = parse("start,end\n2024-01-01,2024-01-10\n");
        assertEquals(1, result.size());
    }

    @Test
    void parse_blankLinesIgnored() throws IOException {
        List<DateRange> result = parse("\n2024-01-01,2024-01-10\n\n2024-02-01,2024-02-28\n");
        assertEquals(2, result.size());
    }

    @Test
    void parse_commentLinesIgnored() throws IOException {
        List<DateRange> result = parse("# comment\n2024-01-01,2024-01-10\n");
        assertEquals(1, result.size());
    }

    @Test
    void parse_invalidDate_throwsException() {
        // First line is a valid range; second line has a bad date (not on line 1
        // so the header-skip path is not triggered)
        assertThrows(CsvParser.CsvParseException.class,
                () -> parse("2024-01-01,2024-01-10\nnot-a-date,2024-02-10\n"));
    }

    @Test
    void parse_startAfterEnd_throwsException() {
        assertThrows(CsvParser.CsvParseException.class,
                () -> parse("2024-01-31,2024-01-01\n"));
    }

    @Test
    void parse_missingColumn_throwsException() {
        assertThrows(CsvParser.CsvParseException.class,
                () -> parse("2024-01-01\n"));
    }

    @Test
    void parse_emptyInput_returnsEmptyList() throws IOException {
        assertTrue(parse("").isEmpty());
    }

    @Test
    void parse_fromFile(@TempDir Path tempDir) throws IOException {
        Path csv = tempDir.resolve("ranges.csv");
        Files.writeString(csv, "2024-06-01,2024-06-30\n2024-07-01,2024-07-15\n");
        List<DateRange> result = CsvParser.parse(csv);
        assertEquals(2, result.size());
    }
}
