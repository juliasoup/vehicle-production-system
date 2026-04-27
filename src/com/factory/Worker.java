package com.factory;

import java.util.concurrent.Semaphore;

public class Worker extends Thread {
    private int id;
    private int stationId;
    private Semaphore leftTool;
    private Semaphore rightTool;
    private Factory factory;

    public Worker(int id, int stationId, Semaphore leftTool, Semaphore rightTool, Factory factory) {
        this.id = id;
        this.stationId = stationId;
        this.leftTool = leftTool;
        this.rightTool = rightTool;
        this.factory = factory;
    }

    @Override
    public void run() {
        while (true) {
            try {
                produce();
                Thread.sleep(500);
            } catch (InterruptedException e) {
                interrupt();
                break;
            }
        }
    }

    private void produce() throws InterruptedException {
        if (id == 0) {
            rightTool.acquire();
            leftTool.acquire();
        } else {
            leftTool.acquire();
            rightTool.acquire();
        }

        try {
            boolean hasParts = factory.requestParts(1, stationId, id);

            if (!hasParts) {
                System.out.println("Estação " + stationId + " - Worker " + id + " sem peças para produzir.");
                return;
            }

            Vehicle vehicle = new Vehicle(stationId, id);
            System.out.println("Worker " + id + " da estação " + stationId + " produziu " + vehicle);

            factory.storeVehicle(vehicle);

        } finally {
            leftTool.release();
            rightTool.release();
        }
    }
}