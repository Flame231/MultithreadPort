package org.example.mulithreadport;

import org.example.mulithreadport.sheep.Ship;

import java.util.ArrayDeque;
import java.util.Optional;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

public class ShipQueue {
    private final Lock lock = new ReentrantLock();
    private final ArrayDeque<Ship> ships;

    public ShipQueue(ArrayDeque<Ship> ships) {
        this.ships = ships;
    }

    public Optional<Ship> nextShip() {
        lock.lock();
        try {
                return Optional.ofNullable(ships.poll());
        } finally {
            lock.unlock();
        }
    }
}
