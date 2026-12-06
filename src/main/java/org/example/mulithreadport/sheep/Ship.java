package org.example.mulithreadport.sheep;

import org.example.mulithreadport.Pier;
import org.example.mulithreadport.Piers;

import java.util.List;
import java.util.concurrent.TimeUnit;

public class Ship extends Thread {

    private Piers piers;

    public void setPiers(Piers piers) {
        this.piers = piers;
    }

    protected int shipCapacity;
    protected int containersToLoad;
    protected int containersToUnload;
    protected int currentContainers;

    public Ship(List<Integer> args) {
        this.shipCapacity = args.get(0);
        this.containersToLoad = args.get(1);
        this.containersToUnload = args.get(2);
        this.currentContainers = args.get(3);
    }

    @Override
    public void run() {
        Pier pier = null;
        try {
            pier = piers.getPier();
            while (containersToLoad > 0 || containersToUnload > 0) {
                if (containersToLoad > 0 && currentContainers < shipCapacity) {
                    if (pier.unloadFromPort(currentContainers, containersToUnload)) {
                        currentContainers++;
                        containersToLoad--;
                        TimeUnit.MILLISECONDS.sleep(200);
                    }
                }
                if (containersToUnload > 0 && currentContainers > 0) {
                    if (pier.loadToPort()) {
                        currentContainers--;
                        containersToUnload--;
                        TimeUnit.MILLISECONDS.sleep(200);
                    }
                }
            }
        } catch (InterruptedException e) {
            throw new RuntimeException();
        } finally {
            if (pier != null) {
                piers.addPier(pier);
            }
        }
    }


    public int getCurrentContainers() {
        return currentContainers;
    }
}