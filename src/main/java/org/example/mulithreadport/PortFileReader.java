package org.example.mulithreadport;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;

public class PortFileReader {
    List<String> read(Path filepath) throws IOException {
       List<String> list =  Files.readAllLines(filepath, StandardCharsets.UTF_8);
        list.removeIf(s -> s == null || s.isBlank());

        return list;
    }
}
