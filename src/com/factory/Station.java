package com.factory;

import java.util.concurrent.Semaphore;

public class Station {

    private int stationId;
    private Worker[] workers;
    private Semaphore[] tools;

    public Station(int stationId, Factory factory) {
        this.stationId = stationId;

        int numberOfWorkers = 5;
        this.workers = new Worker[numberOfWorkers];
        this.tools = new Semaphore[numberOfWorkers];

        for (int i = 0; i < numberOfWorkers; i++) {
            tools[i] = new Semaphore(1);
        }

        for (int i = 0; i < numberOfWorkers; i++) {
            Semaphore leftTool = tools[i];
            Semaphore rightTool = tools[(i + 1) % numberOfWorkers];

            workers[i] = new Worker(i, stationId, leftTool, rightTool, factory);
        }
    }

    public void startWorkers() {
        for (Worker worker : workers) {
            worker.start();
        }
    }

    public int getStationId() {
        return stationId;
    }
}