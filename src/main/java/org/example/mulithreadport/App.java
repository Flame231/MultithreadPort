package org.example.mulithreadport;

import org.example.mulithreadport.parser.PortParser;
import org.example.mulithreadport.parser.ShipParser;
import org.example.mulithreadport.parser.impl.Parser;
import org.example.mulithreadport.sheep.Ship;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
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
        Port port = portParser.parse(list);
        List<Ship> shipList = shipParser.parse(list);

        try (ExecutorService executorService = Executors.newFixedThreadPool(3);) {
            for (int i = 0; i < 4; i++) {
                executorService.execute(shipList.get(i));
            }
        }
        Thread.currentThread().sleep(3000);
        System.out.println(port.getWarehouse());
    }
}
