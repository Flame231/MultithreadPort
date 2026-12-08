package org.example.port.concurrency;

import org.example.port.model.Pier;
import org.example.port.model.Port;

import java.util.ArrayDeque;
import java.util.Queue;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

public final class PierPool {
    private static final Logger LOGGER = Logger.getLogger(PierPool.class.getName());

    private final Lock lock = new ReentrantLock();
    private final Queue<Pier> availablePiers = new ArrayDeque<>();
    private final Condition pierAvailable = lock.newCondition();

    public PierPool(Port port) {
        for (int i = 0; i < port.getPierCount(); i++) {
            availablePiers.add(new Pier(port, i + 1));
        }
    }

    public Pier acquirePier() throws InterruptedException {
        lock.lockInterruptibly();
        try {
            while (availablePiers.isEmpty()) {
                LOGGER.info("event=PIER_WAIT available=0");
                pierAvailable.await();
                LOGGER.fine("event=PIER_WAIT_ENDED rechecking_availability=true");
            }
            Pier pier = availablePiers.remove();
            LOGGER.log(Level.INFO, "event=PIER_ACQUIRED pier={0} available={1}",
                    new Object[]{pier.getId(), availablePiers.size()});
            return pier;
        } finally {
            lock.unlock();
        }
    }

    public void releasePier(Pier pier) {
        lock.lock();
        try {
            availablePiers.add(pier);
            LOGGER.log(Level.INFO, "event=PIER_RELEASED pier={0} available={1}",
                    new Object[]{pier.getId(), availablePiers.size()});
            pierAvailable.signal();
        } finally {
            lock.unlock();
        }
    }
}
