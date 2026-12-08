package org.example.port.io;

import junit.framework.TestCase;
import org.example.port.PortApplication;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class PortScenarioReaderTest extends TestCase {
    public void testExternalFileIgnoresBlankLinesAndSurroundingWhitespace() throws IOException {
        Path scenarioFile = Files.createTempFile("port-scenario-", ".txt");
        try {
            Files.writeString(scenarioFile, " 100 \n\n  \n5\n6\n90\n", StandardCharsets.UTF_8);

            assertEquals(List.of("100", "5", "6", "90"), new PortScenarioReader().read(scenarioFile));
        } finally {
            Files.deleteIfExists(scenarioFile);
        }
    }

    public void testDefaultScenarioIsAvailableAsClasspathResource() throws IOException {
        List<String> inputLines = new PortScenarioReader().readResource(PortApplication.SCENARIO_RESOURCE_PATH);

        assertEquals(20, inputLines.size());
        assertEquals(List.of("100", "5", "6", "90"), inputLines.subList(0, 4));
        assertFalse(inputLines.stream().anyMatch(String::isBlank));
    }

    public void testMissingResourceProducesIOException() {
        try {
            new PortScenarioReader().readResource("/missing-port-scenario.txt");
            fail("Expected a missing scenario to be reported");
        } catch (IOException expected) {
            assertTrue(expected.getMessage().contains("Scenario resource not found"));
        }
    }
}
