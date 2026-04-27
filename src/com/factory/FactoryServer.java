package com.factory;

import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.ServerSocket;
import java.net.Socket;

public class FactoryServer {
    public static void main(String[] args) throws Exception {
        Factory factory = new Factory();

        for (int i = 0; i < 4; i++) {
            new Station(i + 1, factory).startWorkers();
        }

        ServerSocket server = new ServerSocket(5000);

        while (true) {
            Socket socket = server.accept();
            new Thread(() -> {
                try {
                    ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
                    ObjectInputStream in = new ObjectInputStream(socket.getInputStream());
                    
                    int storeId = in.readInt();
                    
                    while (true) {
                        in.readObject();
                        Vehicle v = factory.getVehicleBuffer().take();
                        out.writeObject(v);
                        out.flush();
                        
                        int storePosition = in.readInt();
                        
                        System.out.println("[LOG VENDA PARA LOJA] vehicleId:" + v.getId() + 
                                ", color:" + v.getColor() + ", type:" + v.getType() + 
                                ", stationId:" + v.getStationId() + ", workerId:" + v.getWorkerId() + 
                                ", beltPosition:" + v.getBeltPosition() + 
                                ", lojaId:" + storeId + ", storeBeltPosition:" + storePosition);
                    }
                } catch (Exception e) {}
            }).start();
        }
    }
}