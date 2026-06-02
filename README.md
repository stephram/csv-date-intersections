# date-range-intersections

A command-line Java tool that computes the total number of days covered by **both** of two sets of date ranges supplied as CSV files.

## How it works

Given two CSV files, each containing a list of date ranges, the tool calculates how many calendar days appear in at least one range from file 1 **and** at least one range from file 2.

The algorithm:
1. Merges overlapping or adjacent ranges within each file into a sorted list of non-overlapping intervals (prevents double-counting days).
2. Walks the two merged lists with a two-pointer sweep to collect pairwise intersections.
3. Sums the day counts of all intersections and prints the result.

## Requirements

- Java 11+
- Maven 3.6+

## Build

```bash
mvn package
```

This produces `target/date-range-intersections.jar`.

## Usage

```bash
java -jar target/date-range-intersections.jar <file1.csv> <file2.csv>
```

### Example

```bash
java -jar target/date-range-intersections.jar sample-data/file1.csv sample-data/file2.csv
```

Output:
```
File 1: file1.csv — 3 range(s)
File 2: file2.csv — 3 range(s)
Overlapping days: 57
```

## CSV format

Each file must contain one date range per line with two comma-separated columns in `dd/mm/yyyy` format:

```
dd/mm/yyyy,dd/mm/yyyy
dd/mm/yyyy,dd/mm/yyyy
...
```

- An optional header row (e.g. `start,end`) is detected and skipped automatically.
- Blank lines are ignored.
- Lines beginning with `#` are treated as comments and ignored.
- Ranges within a file may overlap — they are merged before intersection is calculated.

## Project structure

```
src/
  main/java/com/example/
    Main.java                  # Entry point and CLI argument handling
    DateRange.java             # Immutable date range with intersection logic
    CsvParser.java             # CSV parsing into DateRange lists
    IntersectionCalculator.java # Merge and two-pointer intersection algorithm
  test/java/com/example/
    CsvParserTest.java
    IntersectionCalculatorTest.java
sample-data/
  file1.csv
  file2.csv
```

## Running tests

```bash
mvn test
```

## Exit codes

| Code | Meaning |
|------|---------|
| 0 | Success |
| 1 | Missing or unreadable input file |
| 2 | CSV parse error or I/O error |
