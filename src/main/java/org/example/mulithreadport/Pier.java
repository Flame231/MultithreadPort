package org.example.mulithreadport;

import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

public class Pier {

    Port port = Port.getInstance();
    Lock lock = new ReentrantLock();

    public Pier(Port port) {
        this.port = port;
    }


    public boolean loadToPort() {
        return port.load();
    }

    public boolean unloadFromPort(int currentContainers, int containersToUnload) {
        return port.unload(currentContainers, containersToUnload);
    }
}
