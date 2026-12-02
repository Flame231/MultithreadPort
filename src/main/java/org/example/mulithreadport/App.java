package org.example.mulithreadport;

import org.example.mulithreadport.parser.PortParser;
import org.example.mulithreadport.parser.ShipParser;
import org.example.mulithreadport.parser.impl.Parser;
import org.example.mulithreadport.sheep.Ship;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Hello world!
 *
 */
public class App {
    public static final String FILEPATH = "add/ships.txt";

    public static void main(String[] args) throws IOException, InterruptedException {

        PortFileReader portFileReader = new PortFileReader();
        List<String> list = portFileReader.read(Path.of(FILEPATH));
        Parser<Port> portParser = new PortParser();
        Parser<ShipQueue> shipParser = new ShipParser();
        Port port = portParser.parse(list);
        ShipQueue ships = shipParser.parse(list);
        List<Pier> list1 = new ArrayList<>();
        for (int i = 0; i < 3; i++) {
            list1.add(new Pier(ships, port));
        }
        for (Pier pier : list1) {
            pier.start();
        }

        System.out.println(port.getWarehouse());
    }
}
