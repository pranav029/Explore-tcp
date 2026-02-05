package org.example;

import java.io.*;
import java.net.Socket;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;
import java.util.function.Consumer;

public class Client {
    public static void main(String[] args) {
        try (Socket socket = new Socket("localhost", 9001)) {
            OutputStream outputStream = socket.getOutputStream();
            BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(outputStream));
            if (socket.isConnected()) {
                Thread.ofVirtual().start(() -> readMessage(socket));
                sendMessage((msg) -> {
                    try {
                        String[] comps = Arrays.stream(msg.split("\\s+")).map(String::trim).toArray(String[]::new);
                        List<String> req = new ArrayList<>();
                        req.add(comps[0]);
                        for (int i = 1; i < comps.length; ++i) {
                            req.add(String.valueOf(comps[i].length()));
                            req.add(comps[i]);
                        }
                        String finalReq = String.join("\n", req);
                        writer.write(finalReq);
                        writer.newLine();
                        writer.write("1");
                        writer.newLine();
                        writer.write(0x03);
                        writer.newLine();
                        writer.flush();
                    } catch (Exception e) {
                        System.err.println(e.getMessage());
                    }

                });
            }
        } catch (IOException e) {
            System.err.println("Error " + e.getMessage());
        }
    }

    private static void sendMessage(Consumer<String> writer) {
        while (true) {
            Scanner scanner = new java.util.Scanner(System.in);
            String value = scanner.nextLine();
            writer.accept(value);
        }
    }

    private static void readMessage(Socket socket) {
        try {
            InputStream inStream = socket.getInputStream();
            BufferedReader bReader = new BufferedReader(new InputStreamReader(inStream));
            String line;
            System.out.println("Start reading");
            while ((line = bReader.readLine()) != null) {
                System.out.println(line);
            }
            System.out.println("reading stopped");
        } catch (IOException e) {
            System.err.println(e.getMessage());
        }

    }
}
