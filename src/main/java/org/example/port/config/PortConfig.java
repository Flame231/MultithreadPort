package org.example.port.config;

public record PortConfig(int warehouseCapacity, int maxContainersPerTransfer,
                         int pierCount, int initialStoredContainerCount) {
    public PortConfig {
        if (warehouseCapacity <= 0 || maxContainersPerTransfer <= 0 || pierCount <= 0) {
            throw new IllegalArgumentException("Capacity, transfer limit and pier count must be positive");
        }
        if (initialStoredContainerCount < 0 || initialStoredContainerCount > warehouseCapacity) {
            throw new IllegalArgumentException("Initial container count must fit in the warehouse");
        }
    }
}
