package org.example.port.config;

public record ShipConfig(int containerCapacity, int containersToLoad,
                         int containersToUnload, int initialContainerCount) {
    public ShipConfig {
        if (containerCapacity <= 0 || containersToLoad < 0 || containersToUnload < 0) {
            throw new IllegalArgumentException("Capacity must be positive and transfer counts nonnegative");
        }
        if (initialContainerCount < 0 || initialContainerCount > containerCapacity) {
            throw new IllegalArgumentException("Initial container count must fit on the ship");
        }
        long finalContainerCount = (long) initialContainerCount + containersToLoad - containersToUnload;
        if (finalContainerCount < 0 || finalContainerCount > containerCapacity) {
            throw new IllegalArgumentException("Final container count must fit on the ship");
        }
    }
}
