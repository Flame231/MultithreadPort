package org.example.mulithreadport.parser;


import org.example.mulithreadport.parser.impl.Parser;

import org.example.mulithreadport.Port;
import java.util.List;

public class PortParser implements Parser<Port> {

    @Override
    public Port parse(List<String> text) {
        int[] array = new int[4];
        for (int i = 0; i < array.length; i++) {
            array[i] = Integer.parseInt(text.get(i));
        }
        return Port.getInstance(array);
    }
}
