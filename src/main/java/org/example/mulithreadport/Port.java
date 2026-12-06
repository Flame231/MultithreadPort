package org.example.mulithreadport;


import java.sql.Time;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

public class Port {
    private final int warehouseCapacity;
    private final int loadUnloadBound;
    private final int seaPierCount;
    private int warehouse;

    private final Condition notEmpty = lock.newCondition();
    private final Condition notFull = lock.newCondition();

    private static Lock lock = new ReentrantLock();
    private static Port reference;

    private Port(int... args) {
        this.warehouseCapacity = args[0];
        this.loadUnloadBound = args[1];
        this.seaPierCount = args[2];
        this.warehouse = args[3];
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


    public boolean load() {
        lock.lock();
        try {
            while (warehouse == 100) {
                notFull.await();
            }
            System.out.println("loading");
            warehouse++;
            notEmpty.signal();
            return true;
        } catch (InterruptedException e) {
            throw new RuntimeException();
        } finally {
            lock.unlock();
        }
    }


    public boolean unload(int currentContainers, int containersToUnload) {
        lock.lock();
        try {
            while (warehouse == 0) {
                if (containersToUnload != 0 && currentContainers != 0) {
                    return false;
                }
                notEmpty.await();
            }
            System.out.println("unloading");
            warehouse--;
            notFull.signal();
            return true;
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        } finally {
            lock.unlock();

        }
    }

    public int getSeaPierCount() {
        return seaPierCount;
    }
}
