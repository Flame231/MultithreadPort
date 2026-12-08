package org.example.port.model;

import org.example.port.config.ShipConfig;

public final class Ship {
    private final int containerCapacity;
    private int containersToLoad;
    private int containersToUnload;
    private int containerCount;

    public Ship(ShipConfig config) {
        containerCapacity = config.containerCapacity();
        containersToLoad = config.containersToLoad();
        containersToUnload = config.containersToUnload();
        containerCount = config.initialContainerCount();
    }

    public boolean hasPendingTransfers() {
        return containersToLoad > 0 || containersToUnload > 0;
    }

    public int getLoadableContainerCount() {
        return Math.min(containersToLoad, containerCapacity - containerCount);
    }

    public int getUnloadableContainerCount() {
        return Math.min(containersToUnload, containerCount);
    }

    public void loadContainers(int transferredContainerCount) {
        if (transferredContainerCount <= 0 || transferredContainerCount > getLoadableContainerCount()) {
            throw new IllegalArgumentException("Container count exceeds the remaining load or free capacity");
        }
        containerCount += transferredContainerCount;
        containersToLoad -= transferredContainerCount;
    }

    public void unloadContainers(int transferredContainerCount) {
        if (transferredContainerCount <= 0 || transferredContainerCount > getUnloadableContainerCount()) {
            throw new IllegalArgumentException("Container count exceeds the remaining unload or cargo");
        }
        containerCount -= transferredContainerCount;
        containersToUnload -= transferredContainerCount;
    }

    public int getContainerCount() {
        return containerCount;
    }

    public int getContainersToLoad() {
        return containersToLoad;
    }

    public int getContainersToUnload() {
        return containersToUnload;
    }
}
