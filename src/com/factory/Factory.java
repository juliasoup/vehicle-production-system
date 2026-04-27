package com.factory;

import java.util.concurrent.Semaphore;

public class Factory {
    private int partsStock = 500;
    private Semaphore stockMutex = new Semaphore(1);
    private Semaphore partsBelt = new Semaphore(5);
    private Buffer vehicleBuffer = new Buffer(40);

    public boolean requestParts(int amount, int stationId, int workerId) throws InterruptedException {
        partsBelt.acquire();
        try {
            stockMutex.acquire();
            try {
                if (partsStock >= amount) {
                    partsStock -= amount;
                    System.out.println("[PEÇAS] estação=" + stationId + ", worker=" + workerId + ", retirou=" + amount + ", estoqueRestante=" + partsStock);
                    return true;
                } else {
                    System.out.println("[PEÇAS] estoque insuficiente para estação=" + stationId + ", worker=" + workerId + ", estoqueRestante=" + partsStock);
                    return false;
                }
            } finally {
                stockMutex.release();
            }
        } finally {
            partsBelt.release();
        }
    }

    public void storeVehicle(Vehicle vehicle) throws InterruptedException {
        int position = vehicleBuffer.put(vehicle);
        System.out.println("[LOG PRODUÇÃO] vehicleId=" + vehicle.getId() + ", color=" + vehicle.getColor() + ", type=" + vehicle.getType() + ", stationId=" + vehicle.getStationId() + ", workerId=" + vehicle.getWorkerId() + ", beltPosition=" + position);
    }

    public Buffer getVehicleBuffer() {
        return vehicleBuffer;
    }

    public int getPartsStock() throws InterruptedException {
        stockMutex.acquire();
        try {
            return partsStock;
        } finally {
            stockMutex.release();
        }
    }
}