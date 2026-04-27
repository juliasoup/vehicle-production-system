package com.factory;

import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.Random;

public class ClientSimulation {
    public static void main(String[] args) {
        for (int i = 1; i <= 20; i++) {
            int clientId = i;
            new Thread(() -> {
                Buffer garage = new Buffer(100);
                Random rand = new Random();
                
                while (true) {
                    try {
                        int storeId = rand.nextInt(3) + 1;
                        Socket socket = new Socket("localhost", 5000 + storeId);
                        
                        ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
                        ObjectInputStream in = new ObjectInputStream(socket.getInputStream());
                        
                        out.writeInt(clientId);
                        out.flush();
                        
                        Vehicle v = (Vehicle) in.readObject();
                        garage.put(v);
                        
                        System.out.println("[GARAGEM CLIENTE " + clientId + "] Guardou vehicleId=" + v.getId() + 
                                " vindo da Loja " + storeId);
                        
                        socket.close();
                        Thread.sleep(1500);
                    } catch (Exception e) {
                        try {
                            Thread.sleep(500);
                        } catch (Exception ignored) {}
                    }
                }
            }).start();
        }
    }
}