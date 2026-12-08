package org.example.port.concurrency;

import junit.framework.TestCase;
import org.example.port.config.PortConfig;
import org.example.port.config.ShipConfig;
import org.example.port.model.Pier;
import org.example.port.model.Port;
import org.example.port.model.Ship;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

public class PortSimulationTest extends TestCase {
    private static final PortConfig PORT_CONFIG = new PortConfig(6, 2, 2, 3);

    private Port port;
    private ExecutorService executor;

    @Override
    protected void setUp() throws InterruptedException {
        port = Port.getInstance(PORT_CONFIG);
        int storedContainerCount = port.getStoredContainerCount();
        if (storedContainerCount > 0) {
            port.retrieveContainers(storedContainerCount, false);
        }
        port.storeContainers(PORT_CONFIG.initialStoredContainerCount(), false);
        executor = Executors.newFixedThreadPool(3);
    }

    @Override
    protected void tearDown() throws InterruptedException {
        executor.shutdownNow();
        assertTrue("Background tasks must stop", executor.awaitTermination(2, TimeUnit.SECONDS));
    }

    public void testTransfersRespectWarehouseCapacityAndAllowChangingDirection() throws InterruptedException {
        assertEquals(3, port.retrieveContainers(20, false));
        assertEquals(0, port.getStoredContainerCount());
        assertEquals(0, port.retrieveContainers(1, true));

        assertEquals(6, port.storeContainers(20, false));
        assertEquals(6, port.getStoredContainerCount());
        assertEquals(0, port.storeContainers(1, true));
    }

    public void testWaitingTransferResumesWhenContainersArrive() throws Exception {
        port.retrieveContainers(3, false);
        CountDownLatch retrievalStarted = new CountDownLatch(1);
        Future<Integer> retrievedCount = executor.submit(() -> {
            retrievalStarted.countDown();
            return port.retrieveContainers(1, false);
        });
        assertTrue(retrievalStarted.await(1, TimeUnit.SECONDS));
        assertWaiting(retrievedCount);

        port.storeContainers(2, false);

        assertEquals(1, retrievedCount.get(1, TimeUnit.SECONDS).intValue());
        assertEquals(1, port.getStoredContainerCount());
    }

    public void testPierPoolWaitsUntilAnAcquiredPierIsReleased() throws Exception {
        PierPool pierPool = new PierPool(port);
        Pier firstPier = pierPool.acquirePier();
        Pier secondPier = pierPool.acquirePier();
        CountDownLatch acquisitionStarted = new CountDownLatch(1);
        Future<Pier> acquiredPier = executor.submit(() -> {
            acquisitionStarted.countDown();
            return pierPool.acquirePier();
        });
        assertTrue(acquisitionStarted.await(1, TimeUnit.SECONDS));
        assertWaiting(acquiredPier);

        pierPool.releasePier(firstPier);

        assertSame(firstPier, acquiredPier.get(1, TimeUnit.SECONDS));
        pierPool.releasePier(firstPier);
        pierPool.releasePier(secondPier);
    }

    public void testConcurrentShipsCompleteRequestsAndConserveContainers() throws Exception {
        PierPool pierPool = new PierPool(port);
        List<Ship> ships = List.of(new Ship(new ShipConfig(6, 3, 2, 2)),
                new Ship(new ShipConfig(6, 2, 3, 3)), new Ship(new ShipConfig(5, 1, 1, 1)));
        List<Future<?>> shipTasks = new ArrayList<>();
        for (Ship ship : ships) {
            shipTasks.add(executor.submit(new ShipTask(ship, pierPool, PORT_CONFIG.maxContainersPerTransfer())));
        }
        for (Future<?> shipTask : shipTasks) {
            shipTask.get(5, TimeUnit.SECONDS);
        }

        assertEquals(3, port.getStoredContainerCount());
        assertEquals(3, ships.get(0).getContainerCount());
        assertEquals(2, ships.get(1).getContainerCount());
        assertEquals(1, ships.get(2).getContainerCount());
        assertFalse(ships.stream().anyMatch(Ship::hasPendingTransfers));
        assertEquals(9, port.getStoredContainerCount() + ships.stream().mapToInt(Ship::getContainerCount).sum());
        assertAllPiersAvailable(pierPool);
    }

    public void testInterruptedShipReleasesPierAndPreservesInterruptStatus() throws Exception {
        port.retrieveContainers(3, false);
        PierPool pierPool = new PierPool(port);
        Ship ship = new Ship(new ShipConfig(2, 1, 0, 0));
        Thread shipThread = new Thread(new ShipTask(ship, pierPool, 1), "interrupted-ship");
        shipThread.start();
        try {
            long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(2);
            while (shipThread.getState() != Thread.State.WAITING && System.nanoTime() < deadline) {
                Thread.sleep(10);
            }
            assertEquals(Thread.State.WAITING, shipThread.getState());
            shipThread.interrupt();
            shipThread.join(1000);

            assertFalse("Interrupted ship must stop", shipThread.isAlive());
            assertTrue(shipThread.isInterrupted());
            assertEquals(0, ship.getContainerCount());
            assertAllPiersAvailable(pierPool);
        } finally {
            shipThread.interrupt();
            shipThread.join(1000);
        }
    }

    private void assertWaiting(Future<?> result) throws Exception {
        try {
            result.get(100, TimeUnit.MILLISECONDS);
            fail("The operation must wait for an available resource");
        } catch (TimeoutException expected) {
            assertFalse(result.isDone());
        }
    }

    private void assertAllPiersAvailable(PierPool pierPool) throws Exception {
        List<Pier> acquiredPiers = new ArrayList<>();
        try {
            for (int i = 0; i < PORT_CONFIG.pierCount(); i++) {
                Future<Pier> acquiredPier = executor.submit(pierPool::acquirePier);
                acquiredPiers.add(acquiredPier.get(1, TimeUnit.SECONDS));
            }
        } finally {
            for (Pier pier : acquiredPiers) {
                pierPool.releasePier(pier);
            }
        }
    }
}
