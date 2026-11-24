package org.example.mulithreadport.sheep;

public class Ship {

    protected int sheepCapacity;
    protected int containersToLoad;
    protected int containersToUpload;
    protected int currentContainersCount;

    public Ship(int... args) {
        this.sheepCapacity = args[0];
        this.containersToLoad = args[1];
        this.containersToUpload = args[2];
        this.currentContainersCount = args[3];
    }

    protected void load() {
    }
}
