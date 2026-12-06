package org.example.mulithreadport;

import java.util.ArrayDeque;
import java.util.Queue;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

public class Piers {
    Lock lock = new ReentrantLock();
    Queue<Pier> piers;
    Condition waitForPier = lock.newCondition();

    public Piers(Port port) {
        this.piers = new ArrayDeque<>();
        for (int i = 0; i < port.getSeaPierCount(); i++) {
            piers.add(new Pier(port));
        }
    }

    public Pier getPier(){
        lock.lock();
        try {
            while (piers.isEmpty()) {
                waitForPier.await();
            }
            return piers.poll();
        }catch (InterruptedException e){
            throw new RuntimeException();
        }
            finally {
            lock.unlock();
        }
    }

    public void addPier(Pier pier) {
        lock.lock();
        try {
            piers.add(pier);
            waitForPier.signal();
        } finally {
            lock.unlock();
        }
    }
}
