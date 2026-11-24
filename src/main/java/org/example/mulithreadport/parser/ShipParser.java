package org.example.mulithreadport.parser;

import org.example.mulithreadport.parser.impl.Parser;
import org.example.mulithreadport.sheep.Ship;

import java.util.List;

public class ShipParser implements Parser<Ship> {
    @Override
    public Ship parse(List<String> text) {
        int[] array = new int[text.size() - 4];
        for (int i = 4; i < 4 + array.length; i++) {
            array[i-4] = Integer.parseInt(text.get(i));
        }
        return new Ship(array);
    }
}
