package org.example.mulithreadport;

import org.example.mulithreadport.parser.PortParser;
import org.example.mulithreadport.parser.ShipParser;
import org.example.mulithreadport.parser.impl.Parser;
import org.example.mulithreadport.sheep.Ship;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

/**
 * Hello world!
 *
 */
public class App {
    public static final String FILEPATH = "add/ships.txt";

    public static void main(String[] args) throws IOException {
        PortFileReader portFileReader = new PortFileReader();
        List<String> list = portFileReader.read(Path.of(FILEPATH));
        Parser<Port> portParser = new PortParser();
        Parser<Ship> shipParser = new ShipParser();
        Port port = portParser.parse(list);
        Ship ship = shipParser.parse(list);

    }
}
