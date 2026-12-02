package org.example.mulithreadport;

import org.example.mulithreadport.sheep.Ship;

import java.util.Optional;

public class Pier extends Thread {

    ShipQueue ships;
    Port port = Port.getInstance();


    public Pier(ShipQueue ships, Port port) {
        this.ships = ships;
        this.port = port;
    }

    @Override
    public void run() {
        Optional<Ship> optionalShip = ships.nextShip();
        while (optionalShip.isPresent()) {
            Ship ship = optionalShip.get();
            ship.setPier(this);
            ship.run();
            optionalShip = ships.nextShip();
        }
    }

    public boolean loadToPort() throws InterruptedException {
       return port.load();
    }

    public boolean unloadFromPort() throws InterruptedException {
       return port.unload();
    }
}
