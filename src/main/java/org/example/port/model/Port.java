package org.example.port.model;

import org.example.port.config.PortConfig;

import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

public final class Port {
    private static final Logger LOGGER = Logger.getLogger(Port.class.getName());

    private static volatile Port instance;

    private final int warehouseCapacity;
    private final int pierCount;
    private int storedContainerCount;

    private final Lock lock = new ReentrantLock();
    private final Condition warehouseNotEmpty = lock.newCondition();
    private final Condition warehouseNotFull = lock.newCondition();

    private Port(PortConfig config) {
        warehouseCapacity = config.warehouseCapacity();
        pierCount = config.pierCount();
        storedContainerCount = config.initialStoredContainerCount();
    }

    public static synchronized Port getInstance(PortConfig config) {
        if (instance == null) {
            instance = new Port(config);
        }
        return instance;
    }

    public static Port getInstance() {
        Port port = instance;
        if (port == null) {
            throw new IllegalStateException("Port must be initialized with a PortConfig first");
        }
        return port;
    }

    public int storeContainers(int requestedContainerCount, boolean shipCanLoad) throws InterruptedException {
        requirePositiveContainerCount(requestedContainerCount);
        lock.lockInterruptibly();
        try {
            while (storedContainerCount == warehouseCapacity) {
                if (shipCanLoad) {
                    LOGGER.log(Level.INFO, "event=WAREHOUSE_FULL_SWITCH_TO_LOADING stored={0}/{1}",
                            new Object[]{storedContainerCount, warehouseCapacity});
                    return 0;
                }
                LOGGER.log(Level.INFO, "event=WAREHOUSE_SPACE_WAIT requested={0} stored={1}/{2}",
                        new Object[]{requestedContainerCount, storedContainerCount, warehouseCapacity});
                warehouseNotFull.await();
                LOGGER.fine("event=WAREHOUSE_SPACE_WAIT_ENDED rechecking_capacity=true");
            }
            int transferredContainerCount = Math.min(requestedContainerCount,
                    warehouseCapacity - storedContainerCount);
            storedContainerCount += transferredContainerCount;
            LOGGER.log(Level.INFO, "event=WAREHOUSE_STORED requested={0} transferred={1} stored={2}/{3}",
                    new Object[]{requestedContainerCount, transferredContainerCount,
                            storedContainerCount, warehouseCapacity});
            warehouseNotEmpty.signalAll();
            return transferredContainerCount;
        } finally {
            lock.unlock();
        }
    }

    public int retrieveContainers(int requestedContainerCount, boolean shipCanUnload) throws InterruptedException {
        requirePositiveContainerCount(requestedContainerCount);
        lock.lockInterruptibly();
        try {
            while (storedContainerCount == 0) {
                if (shipCanUnload) {
                    LOGGER.log(Level.INFO, "event=WAREHOUSE_EMPTY_SWITCH_TO_UNLOADING stored=0/{0}",
                            warehouseCapacity);
                    return 0;
                }
                LOGGER.log(Level.INFO, "event=WAREHOUSE_CONTAINERS_WAIT requested={0} stored=0/{1}",
                        new Object[]{requestedContainerCount, warehouseCapacity});
                warehouseNotEmpty.await();
                LOGGER.fine("event=WAREHOUSE_CONTAINERS_WAIT_ENDED rechecking_inventory=true");
            }
            int transferredContainerCount = Math.min(requestedContainerCount, storedContainerCount);
            storedContainerCount -= transferredContainerCount;
            LOGGER.log(Level.INFO, "event=WAREHOUSE_RETRIEVED requested={0} transferred={1} stored={2}/{3}",
                    new Object[]{requestedContainerCount, transferredContainerCount,
                            storedContainerCount, warehouseCapacity});
            warehouseNotFull.signalAll();
            return transferredContainerCount;
        } finally {
            lock.unlock();
        }
    }

    private static void requirePositiveContainerCount(int requestedContainerCount) {
        if (requestedContainerCount <= 0) {
            throw new IllegalArgumentException("Requested container count must be positive");
        }
    }

    public int getStoredContainerCount() {
        lock.lock();
        try {
            return storedContainerCount;
        } finally {
            lock.unlock();
        }
    }

    public int getPierCount() {
        return pierCount;
    }
}
