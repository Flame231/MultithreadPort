package org.example.mulithreadport;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class PortFileReader {
    List<String> read(Path filepath) throws IOException {
        return Files.readAllLines(filepath, StandardCharsets.UTF_8);
    }
}
