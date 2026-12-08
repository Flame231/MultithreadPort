package org.example.port.io;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class PortScenarioReader {
    public List<String> read(Path filePath) throws IOException {
        try (BufferedReader reader = Files.newBufferedReader(filePath, StandardCharsets.UTF_8)) {
            return readLines(reader);
        }
    }

    public List<String> readResource(String resourcePath) throws IOException {
        InputStream input = PortScenarioReader.class.getResourceAsStream(resourcePath);
        if (input == null) {
            throw new IOException("Scenario resource not found: " + resourcePath);
        }
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(input, StandardCharsets.UTF_8))) {
            return readLines(reader);
        }
    }

    private List<String> readLines(BufferedReader reader) throws IOException {
        List<String> inputLines = new ArrayList<>();
        String line;
        while ((line = reader.readLine()) != null) {
            if (!line.isBlank()) {
                inputLines.add(line.trim());
            }
        }
        return List.copyOf(inputLines);
    }
}
