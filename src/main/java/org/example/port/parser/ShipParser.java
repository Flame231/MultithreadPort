package org.example.port.parser;

import org.example.port.config.ShipConfig;

import java.util.ArrayList;
import java.util.List;

public final class ShipParser implements Parser<List<ShipConfig>> {
    private static final int SHIP_PARAMETER_COUNT = 4;

    @Override
    public List<ShipConfig> parse(List<String> inputLines) {
        int shipParameterCount = inputLines.size() - PortParser.PARAMETER_COUNT;
        if (shipParameterCount < 0 || shipParameterCount % SHIP_PARAMETER_COUNT != 0) {
            throw new IllegalArgumentException("Each ship configuration requires four parameters after the port header");
        }
        List<ShipConfig> shipConfigs = new ArrayList<>();
        for (int offset = PortParser.PARAMETER_COUNT; offset < inputLines.size(); offset += SHIP_PARAMETER_COUNT) {
            int containerCapacity = Integer.parseInt(inputLines.get(offset));
            int containersToLoad = Integer.parseInt(inputLines.get(offset + 1));
            int containersToUnload = Integer.parseInt(inputLines.get(offset + 2));
            int initialContainerCount = Integer.parseInt(inputLines.get(offset + 3));
            shipConfigs.add(new ShipConfig(containerCapacity, containersToLoad,
                    containersToUnload, initialContainerCount));
        }
        return List.copyOf(shipConfigs);
    }
}
