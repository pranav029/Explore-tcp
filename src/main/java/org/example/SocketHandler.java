package org.example;

import java.io.*;
import java.net.Socket;

public class SocketHandler {
    private final Socket socket;
    private final CommandHandler commandHandler;


    public SocketHandler(Socket socket, CommandHandler commandHandler) {
        this.socket = socket;
        this.commandHandler = commandHandler;
    }

    public void init() {
        try (SocketReader socketReader = new SocketReader(socket.getInputStream());) {
            byte[] data;
            while ((data = socketReader.read()) != null) {
                String cmd = new String(data);
                if (cmd.isBlank()) {
                    sendResponse(StringUtil.InvalidRequest());
                    continue;
                }
                byte[] response = commandHandler.handleCommand(cmd, socketReader);
                System.out.println("Handling complete");
                sendResponse(response);
                socketReader.read();
            }
        } catch (IOException e) {
            System.err.println(e.getMessage());
        }
    }


    private void sendResponse(byte[] response) {
        try {
            OutputStream oStream = socket.getOutputStream();
            oStream.write(response);
            oStream.write('\n');
            oStream.flush();
        } catch (IOException e) {
            System.err.println(e.getMessage());
        }
    }
}
