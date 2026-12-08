package ph.butuan.smarttraffic.util;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.List;

public final class CsvExporter {
    private CsvExporter() {
    }

    public static void write(Path destination, List<String> headers, List<List<String>> rows)
            throws IOException {
        if (destination == null || headers == null || headers.isEmpty() || rows == null) {
            throw new IllegalArgumentException("CSV destination, headers, and rows are required.");
        }
        for (List<String> row : rows) {
            if (row == null || row.size() != headers.size()) {
                throw new IllegalArgumentException("Every CSV row must match the header column count.");
            }
        }
        try (BufferedWriter writer = Files.newBufferedWriter(destination, StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING, StandardOpenOption.WRITE)) {
            writeRow(writer, headers);
            for (List<String> row : rows) {
                writeRow(writer, row);
            }
        }
    }

    private static void writeRow(BufferedWriter writer, List<String> values) throws IOException {
        for (int index = 0; index < values.size(); index++) {
            if (index > 0) {
                writer.write(',');
            }
            String value = values.get(index) == null ? "" : values.get(index);
            writer.write('"');
            writer.write(value.replace("\"", "\"\""));
            writer.write('"');
        }
        writer.write("\r\n");
    }
}
