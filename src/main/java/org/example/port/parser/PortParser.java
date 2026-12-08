package org.example.port.parser;

import org.example.port.config.PortConfig;

import java.util.List;

public final class PortParser implements Parser<PortConfig> {
    static final int PARAMETER_COUNT = 4;

    @Override
    public PortConfig parse(List<String> inputLines) {
        if (inputLines.size() < PARAMETER_COUNT) {
            throw new IllegalArgumentException("Port configuration requires four parameters");
        }
        int warehouseCapacity = Integer.parseInt(inputLines.get(0));
        int maxContainersPerTransfer = Integer.parseInt(inputLines.get(1));
        int pierCount = Integer.parseInt(inputLines.get(2));
        int initialStoredContainerCount = Integer.parseInt(inputLines.get(3));
        return new PortConfig(warehouseCapacity, maxContainersPerTransfer,
                pierCount, initialStoredContainerCount);
    }
}
