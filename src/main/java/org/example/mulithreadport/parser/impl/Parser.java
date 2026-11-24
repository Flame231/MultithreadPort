package org.example.mulithreadport.parser.impl;

import java.util.List;

public interface Parser<T> {
    T parse(List<String> text);
}
