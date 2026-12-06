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
        Parser<List<Ship>> shipParser = new ShipParser();
        List<Ship> ships = shipParser.parse(list);
        Port port = portParser.parse(list);
        Piers piers = new Piers(port);
        for (Ship ship : ships) {
            ship.setPiers(piers);
        }
        for (Ship ship : ships) {
            ship.start();
        }
        System.out.println(port.getWarehouse());
    }
}
