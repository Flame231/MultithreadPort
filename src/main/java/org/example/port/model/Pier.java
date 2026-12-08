package org.example.port.model;

public final class Pier {
    private final Port port;
    private final int id;

    public Pier(Port port, int id) {
        this.port = port;
        this.id = id;
    }

    public int getId() {
        return id;
    }

    public int loadShip(int requestedContainerCount, boolean shipCanUnload) throws InterruptedException {
        return port.retrieveContainers(requestedContainerCount, shipCanUnload);
    }

    public int unloadShip(int requestedContainerCount, boolean shipCanLoad) throws InterruptedException {
        return port.storeContainers(requestedContainerCount, shipCanLoad);
    }
}
