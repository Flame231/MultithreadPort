package org.example.mulithreadport.sheep;

import org.example.mulithreadport.Pier;

import java.util.List;
import java.util.concurrent.TimeUnit;

public class Ship implements Runnable {

    protected Pier pier;

    public void setPier(Pier pier) {
        this.pier = pier;
    }

    protected int sheepCapacity;
    protected int containersToLoad;
    protected int containersToUnload;
    protected int currentContainers;

    public Ship(List<Integer> args) {
        this.sheepCapacity = args.get(0);
        this.containersToLoad = args.get(1);
        this.containersToUnload = args.get(2);
        this.currentContainers = args.get(3);
    }

    @Override
    public void run() {
        try {
            while (containersToLoad > 0 || containersToUnload > 0) {
                loadToShip();
                unloadFromShip();
            }
        } catch (InterruptedException e) {
            throw new RuntimeException();
        }
        System.out.println("Ship, containers: " + getCurrentContainers());
    }

    private void loadToShip() throws InterruptedException {
        if (containersToLoad > 0) {
            if (currentContainers < sheepCapacity) {
                if (pier.unloadFromPort()) {
                    containersToLoad--;
                    currentContainers++;
                    TimeUnit.MILLISECONDS.sleep(200);
                }
            }
        }
    }

    private void unloadFromShip() throws InterruptedException {
        if (containersToUnload > 0) {
            if (currentContainers > 0) {
                if (pier.loadToPort()) {
                    containersToUnload--;
                    currentContainers--;
                    TimeUnit.MILLISECONDS.sleep(200);
                }
            }
        }
    }

    public int getCurrentContainers() {
        return currentContainers;
    }
}
