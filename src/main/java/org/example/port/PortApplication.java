package org.example.port;

import org.example.port.concurrency.PierPool;
import org.example.port.concurrency.ShipTask;
import org.example.port.config.PortConfig;
import org.example.port.config.ShipConfig;
import org.example.port.io.PortScenarioReader;
import org.example.port.model.Port;
import org.example.port.model.Ship;
import org.example.port.parser.Parser;
import org.example.port.parser.PortParser;
import org.example.port.parser.ShipParser;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.LogManager;
import java.util.logging.Logger;

public final class PortApplication {
    private static final Logger LOGGER = Logger.getLogger(PortApplication.class.getName());
    public static final String SCENARIO_RESOURCE_PATH = "/data/port-scenario.txt";

    private PortApplication() {
    }

    public static void main(String[] args) throws IOException, InterruptedException {
        configureLogging();
        try {
            runSimulation(args);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            LOGGER.log(Level.WARNING, "event=APPLICATION_INTERRUPTED", e);
            throw e;
        } catch (IOException | RuntimeException e) {
            LOGGER.log(Level.SEVERE, "event=APPLICATION_FAILED", e);
            throw e;
        }
    }

    private static void runSimulation(String[] args) throws IOException, InterruptedException {
        String scenarioSource = args.length == 0 ? "classpath:" + SCENARIO_RESOURCE_PATH
                : Path.of(args[0]).toAbsolutePath().toString();
        LOGGER.log(Level.INFO, "event=APPLICATION_STARTED scenario={0}", scenarioSource);
        PortScenarioReader scenarioReader = new PortScenarioReader();
        List<String> inputLines = args.length == 0
                ? scenarioReader.readResource(SCENARIO_RESOURCE_PATH)
                : scenarioReader.read(Path.of(args[0]));
        Parser<PortConfig> portParser = new PortParser();
        Parser<List<ShipConfig>> shipParser = new ShipParser();
        PortConfig portConfig = portParser.parse(inputLines);
        List<ShipConfig> shipConfigs = shipParser.parse(inputLines);
        LOGGER.log(Level.INFO,
                "event=SCENARIO_LOADED ships={0} piers={1} stored={2}/{3} max_containers_per_transfer={4}",
                new Object[]{shipConfigs.size(), portConfig.pierCount(), portConfig.initialStoredContainerCount(),
                        portConfig.warehouseCapacity(), portConfig.maxContainersPerTransfer()});
        Port port = Port.getInstance(portConfig);
        PierPool pierPool = new PierPool(port);

        List<Thread> shipThreads = new ArrayList<>();
        for (int i = 0; i < shipConfigs.size(); i++) {
            Ship ship = new Ship(shipConfigs.get(i));
            Thread shipThread = new Thread(new ShipTask(ship, pierPool,
                    portConfig.maxContainersPerTransfer()), "ship-" + (i + 1));
            shipThread.setUncaughtExceptionHandler((thread, failure) ->
                    LOGGER.log(Level.SEVERE, "event=SHIP_FAILED ship=" + thread.getName(), failure));
            shipThreads.add(shipThread);
            shipThread.start();
        }
        for (Thread shipThread : shipThreads) {
            LOGGER.log(Level.FINE, "event=SHIP_JOIN_WAIT ship={0}", shipThread.getName());
            shipThread.join();
        }
        LOGGER.log(Level.INFO, "event=APPLICATION_FINISHED stored={0}/{1}",
                new Object[]{port.getStoredContainerCount(), portConfig.warehouseCapacity()});
    }

    private static void configureLogging() throws IOException {
        if (System.getProperty("java.util.logging.config.file") != null
                || System.getProperty("java.util.logging.config.class") != null) {
            return;
        }
        try (InputStream configuration = PortApplication.class.getResourceAsStream("/logging.properties")) {
            if (configuration == null) {
                throw new IOException("Logging configuration resource not found: /logging.properties");
            }
            LogManager.getLogManager().readConfiguration(configuration);
        }
    }
}
