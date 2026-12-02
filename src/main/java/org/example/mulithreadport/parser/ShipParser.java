package org.example.mulithreadport.parser;

import org.example.mulithreadport.ShipQueue;
import org.example.mulithreadport.parser.impl.Parser;
import org.example.mulithreadport.sheep.Ship;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import java.util.stream.Collectors;

public class ShipParser implements Parser<ShipQueue> {
    @Override
    public ShipQueue parse(List<String> text) {
        List<Integer> listNumbers = text.stream().map(Integer::parseInt).toList();
        List<Ship> list = new ArrayList<>();
        for (int i = 4; i < text.size(); i = i + 4) {
            List<Integer> shipList = listNumbers.subList(i, i + 4);
            list.add(new Ship(shipList));
        }
        return new ShipQueue(new ArrayDeque<Ship>(list));
    }
}
