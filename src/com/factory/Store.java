package com.factory;

import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.ServerSocket;
import java.net.Socket;

public class Store {
    public static void main(String[] args) throws Exception {
        int storeId = Integer.parseInt(args[0]);
        Buffer storeBuffer = new Buffer(40);

        new Thread(() -> {
            try {
                Socket factorySocket = new Socket("localhost", 5000);
                ObjectOutputStream out = new ObjectOutputStream(factorySocket.getOutputStream());
                ObjectInputStream in = new ObjectInputStream(factorySocket.getInputStream());
                
                out.writeInt(storeId);
                out.flush();

                while (true) {
                    out.writeObject("REQUEST");
                    out.flush();
                    
                    Vehicle v = (Vehicle) in.readObject();
                    int pos = storeBuffer.put(v);
                    
                    out.writeInt(pos);
                    out.flush();
                    
                    System.out.println("[LOG RECEBIMENTO LOJA " + storeId + "] vehicleId=" + v.getId() + 
                            ", color=" + v.getColor() + ", type=" + v.getType() + 
                            ", stationId=" + v.getStationId() + ", workerId=" + v.getWorkerId());
                }
            } catch (Exception e) {}
        }).start();

        ServerSocket clientServer = new ServerSocket(5000 + storeId);
        
        while (true) {
            Socket clientSocket = clientServer.accept();
            new Thread(() -> {
                try {
                    ObjectInputStream in = new ObjectInputStream(clientSocket.getInputStream());
                    ObjectOutputStream out = new ObjectOutputStream(clientSocket.getOutputStream());
                    
                    int clientId = in.readInt();
                    Vehicle v = storeBuffer.take();
                    
                    out.writeObject(v);
                    out.flush();
                    
                    System.out.println("[LOG VENDA CLIENTE LOJA " + storeId + "] vehicleId=" + v.getId() + 
                            ", clientId=" + clientId);
                    
                    clientSocket.close();
                } catch (Exception e) {}
            }).start();
        }
    }
}