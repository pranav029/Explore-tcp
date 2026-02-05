package org.example;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class TcpServer {
    public static void run(int port) {
        KVStore kvStore = new KVStore();
        CommandHandler commandHandler = new CommandHandler(kvStore);
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            while (true) {
                Socket socket = serverSocket.accept();
                System.out.println("Client connected");
                Thread.ofVirtual().start(() -> {
                    var socketHandler = new SocketHandler(socket, commandHandler);
                    socketHandler.init();
                });
            }
        } catch (IOException e) {
            System.out.println("Failed to start server " + e.getMessage());
        }
    }
}
