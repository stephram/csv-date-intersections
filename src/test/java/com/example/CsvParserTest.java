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
        List<DateRange> result = parse("01/01/2024,31/01/2024\n01/03/2024,15/03/2024\n");
        assertEquals(2, result.size());
        assertEquals(LocalDate.parse("2024-01-01"), result.get(0).getStart());
        assertEquals(LocalDate.parse("2024-01-31"), result.get(0).getEnd());
    }

    @Test
    void parse_headerRowSkipped() throws IOException {
        List<DateRange> result = parse("start,end\n01/01/2024,10/01/2024\n");
        assertEquals(1, result.size());
    }

    @Test
    void parse_blankLinesIgnored() throws IOException {
        List<DateRange> result = parse("\n01/01/2024,10/01/2024\n\n01/02/2024,28/02/2024\n");
        assertEquals(2, result.size());
    }

    @Test
    void parse_commentLinesIgnored() throws IOException {
        List<DateRange> result = parse("# comment\n01/01/2024,10/01/2024\n");
        assertEquals(1, result.size());
    }

    @Test
    void parse_invalidDate_throwsException() {
        // First line is a valid range; second line has a bad date (not on line 1
        // so the header-skip path is not triggered)
        assertThrows(CsvParser.CsvParseException.class,
                () -> parse("01/01/2024,10/01/2024\nnot-a-date,10/02/2024\n"));
    }

    @Test
    void parse_startAfterEnd_throwsException() {
        assertThrows(CsvParser.CsvParseException.class,
                () -> parse("31/01/2024,01/01/2024\n"));
    }

    @Test
    void parse_missingColumn_throwsException() {
        assertThrows(CsvParser.CsvParseException.class,
                () -> parse("01/01/2024\n"));
    }

    @Test
    void parse_emptyInput_returnsEmptyList() throws IOException {
        assertTrue(parse("").isEmpty());
    }

    @Test
    void parse_fromFile(@TempDir Path tempDir) throws IOException {
        Path csv = tempDir.resolve("ranges.csv");
        Files.writeString(csv, "01/06/2024,30/06/2024\n01/07/2024,15/07/2024\n");
        List<DateRange> result = CsvParser.parse(csv);
        assertEquals(2, result.size());
    }
}
