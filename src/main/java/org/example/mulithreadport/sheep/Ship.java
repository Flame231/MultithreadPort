package org.example.mulithreadport.sheep;

import org.example.mulithreadport.Port;

import java.util.List;

public class Ship implements Runnable {

    Port port = Port.getInstance();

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
        while (containersToLoad > 0) {
            port.unload();
            containersToLoad--;
            currentContainers++;
        }
        while (containersToUnload > 0) {
            try {
                port.load();
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
            containersToUnload--;
            currentContainers--;
        }
        System.out.println("Ship, containters: " + getCurrentContainers());
    }

    public int getCurrentContainers() {
        return currentContainers;
    }
}
