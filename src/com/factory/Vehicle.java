package com.factory;

import java.io.Serializable;
import java.util.concurrent.Semaphore;

public class Vehicle implements Serializable {
    private static int counter = 0;
    private static final Semaphore idMutex = new Semaphore(1);

    private int id;
    private String type;
    private String color;
    private int stationId;
    private int workerId;
    private int beltPosition;

    public Vehicle(int stationId, int workerId) {
        try {
            idMutex.acquire();
            this.id = ++counter;
        } catch (InterruptedException e) {
            this.id = -1;
        } finally {
            idMutex.release();
        }
        
        this.type = generateType();
        this.color = generateColor();
        this.stationId = stationId;
        this.workerId = workerId;
    }

    private String generateColor() {
        String[] colors = {"Red", "Green", "Blue"};
        return colors[Math.abs(id - 1) % 3];
    }

    private String generateType() {
        String[] types = {"SUV", "Sedan"};
        return types[Math.abs(id - 1) % 2];
    }

    public int getId() {
        return id;
    }

    public String getType() {
        return type;
    }

    public String getColor() {
        return color;
    }

    public int getStationId() {
        return stationId;
    }

    public int getWorkerId() {
        return workerId;
    }

    public int getBeltPosition() {
        return beltPosition;
    }

    public void setBeltPosition(int beltPosition) {
        this.beltPosition = beltPosition;
    }

    @Override
    public String toString() {
        return "Vehicle{" +
                "id=" + id +
                ", type='" + type + '\'' +
                ", color='" + color + '\'' +
                ", stationId=" + stationId +
                ", workerId=" + workerId +
                ", beltPosition=" + beltPosition +
                '}';
    }
}