package org.example.port.parser;

import java.util.List;

public interface Parser<T> {
    T parse(List<String> inputLines);
}
