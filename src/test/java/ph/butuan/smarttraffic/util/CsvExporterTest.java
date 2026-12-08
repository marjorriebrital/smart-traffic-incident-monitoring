package ph.butuan.smarttraffic.util;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CsvExporterTest {
    @Test
    void writesQuotedUtf8CsvAndEscapesEmbeddedQuotes() throws Exception {
        Path destination = Files.createTempFile("smart-traffic-report-", ".csv");
        try {
            CsvExporter.write(destination, List.of("Location", "Description"),
                    List.of(List.of("J.C. Aquino Avenue", "Officer said \"blocked, use detour\"")));

            assertEquals("\"Location\",\"Description\"\r\n"
                            + "\"J.C. Aquino Avenue\",\"Officer said \"\"blocked, use detour\"\"\"\r\n",
                    Files.readString(destination));
        } finally {
            Files.deleteIfExists(destination);
        }
    }

    @Test
    void validatesRowsBeforeTruncatingAnExistingReport() throws Exception {
        Path destination = Files.createTempFile("smart-traffic-report-", ".csv");
        try {
            Files.writeString(destination, "existing report");

            assertThrows(IllegalArgumentException.class,
                    () -> CsvExporter.write(destination, List.of("Only one column"),
                            List.of(List.of("too", "many"))));
            assertEquals("existing report", Files.readString(destination));
        } finally {
            Files.deleteIfExists(destination);
        }
    }
}
