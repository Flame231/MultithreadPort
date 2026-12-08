package org.example.port.concurrency;

import org.example.port.model.Pier;
import org.example.port.model.Ship;

import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;
import java.util.logging.Logger;

public final class ShipTask implements Runnable {
    private static final Logger LOGGER = Logger.getLogger(ShipTask.class.getName());
    private static final long CONTAINER_TRANSFER_DELAY_MILLIS = 200;

    private final Ship ship;
    private final PierPool pierPool;
    private final int maxContainersPerTransfer;

    public ShipTask(Ship ship, PierPool pierPool, int maxContainersPerTransfer) {
        if (maxContainersPerTransfer <= 0) {
            throw new IllegalArgumentException("Transfer limit must be positive");
        }
        this.ship = ship;
        this.pierPool = pierPool;
        this.maxContainersPerTransfer = maxContainersPerTransfer;
    }

    @Override
    public void run() {
        Pier pier = null;
        try {
            LOGGER.log(Level.INFO, "event=SHIP_STARTED containers={0} remaining_load={1} remaining_unload={2}",
                    new Object[]{ship.getContainerCount(), ship.getContainersToLoad(), ship.getContainersToUnload()});
            pier = pierPool.acquirePier();
            while (ship.hasPendingTransfers()) {
                if (ship.getLoadableContainerCount() > 0) {
                    int transferredContainerCount = pier.loadShip(
                            randomTransferCount(ship.getLoadableContainerCount()),
                            ship.getUnloadableContainerCount() > 0);
                    if (transferredContainerCount > 0) {
                        ship.loadContainers(transferredContainerCount);
                        LOGGER.log(Level.INFO,
                                "event=SHIP_LOADED pier={0} transferred={1} containers={2} remaining_load={3} remaining_unload={4}",
                                new Object[]{pier.getId(), transferredContainerCount, ship.getContainerCount(),
                                        ship.getContainersToLoad(), ship.getContainersToUnload()});
                        TimeUnit.MILLISECONDS.sleep(CONTAINER_TRANSFER_DELAY_MILLIS);
                    }
                }
                if (ship.getUnloadableContainerCount() > 0) {
                    int transferredContainerCount = pier.unloadShip(
                            randomTransferCount(ship.getUnloadableContainerCount()),
                            ship.getLoadableContainerCount() > 0);
                    if (transferredContainerCount > 0) {
                        ship.unloadContainers(transferredContainerCount);
                        LOGGER.log(Level.INFO,
                                "event=SHIP_UNLOADED pier={0} transferred={1} containers={2} remaining_load={3} remaining_unload={4}",
                                new Object[]{pier.getId(), transferredContainerCount, ship.getContainerCount(),
                                        ship.getContainersToLoad(), ship.getContainersToUnload()});
                        TimeUnit.MILLISECONDS.sleep(CONTAINER_TRANSFER_DELAY_MILLIS);
                    }
                }
            }
            LOGGER.log(Level.INFO, "event=SHIP_COMPLETED pier={0} containers={1}",
                    new Object[]{pier.getId(), ship.getContainerCount()});
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            LOGGER.log(Level.WARNING,
                    "event=SHIP_INTERRUPTED pier={0} containers={1} remaining_load={2} remaining_unload={3}",
                    new Object[]{pier == null ? "none" : pier.getId(), ship.getContainerCount(),
                            ship.getContainersToLoad(), ship.getContainersToUnload()});
        } finally {
            if (pier != null) {
                pierPool.releasePier(pier);
            }
        }
    }

    private int randomTransferCount(int availableContainerCount) {
        int transferLimit = Math.min(maxContainersPerTransfer, availableContainerCount);
        return ThreadLocalRandom.current().nextInt(transferLimit) + 1;
    }
}
