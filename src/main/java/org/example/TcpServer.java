package org.example;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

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

    private static void handleSocket(Socket socket) throws IOException {
        InputStream inputStream = socket.getInputStream();
        BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(inputStream));
        String line;
        Map<String, byte[]> keyValue = new ConcurrentHashMap<>();
        while ((line = bufferedReader.readLine()) != null) {
            try {
                if (line.isEmpty())
                    continue;
                int keySize = Integer.parseInt(line);
                byte[] buffer = new byte[3];
                int read = 0;
                StringBuilder key = new StringBuilder();
                while (read < keySize) {
                    int toRead = Math.min(buffer.length, keySize - read);
                    int byteRead = inputStream.read(buffer, 0, toRead);
                    if (byteRead == -1) break;
                    key.append(new String(buffer, 0, byteRead));
                    read += byteRead;
                }
                System.out.println(key);
                var outStream = socket.getOutputStream();
                outStream.write(key.toString().getBytes());
                outStream.write('\n');
                outStream.flush();
            } catch (NumberFormatException e) {
                System.err.println(e.getMessage());
            } catch (Exception e) {
                System.err.println(e.getMessage());
                e.printStackTrace();
                break;
            }
        }
    }
}
