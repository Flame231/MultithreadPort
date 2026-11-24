package org.example.mulithreadport;

import java.util.Random;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

public class Port {
    private final int warehouseCapacity;
    private final int loadUnloadBound;
    private final int seaPierCount;
    private int warehouse;
    private static Lock lock = new ReentrantLock();
    private static Port reference;

    private Port(int... args) {
        this.warehouseCapacity = args[0];
        this.warehouse = args[1];
        this.loadUnloadBound = args[2];
        this.seaPierCount = args[3];
    }

    public static Port getInstance() {
        if (reference == null) {
            throw new IllegalStateException("Port is not initialized! Call getInstance(...) with parameters first.");
        }
        return reference;
    }

    public static Port getInstance(int... args) {
        lock.lock();
        try {
            if (reference == null) {
                reference = new Port(args);
            }
        } finally {
            lock.unlock();
        }
        return reference;
    }

    public int getWarehouse() {
        return warehouse;
    }


    public void load() {
        warehouse = warehouse + new Random().nextInt(loadUnloadBound);
    }

    public void unload() {
        warehouse = warehouse - new Random().nextInt(loadUnloadBound);
    }

}
