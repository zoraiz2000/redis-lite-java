package com.zoraiz.kvstore;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public final class KvServer {

    public static void main(String[] args) {
        int port = 6379;
        if (args.length >= 1) {
            try {
                port = Integer.parseInt(args[0]);
            } catch (NumberFormatException ignored) {}
        }

        KeyValueStore store = new KeyValueStore();

        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("Redis-lite listening on port " + port);

            while (true) {
                Socket client = serverSocket.accept();
                Thread t = new Thread(new ClientHandler(client, store));
                t.setDaemon(true); // server exits cleanly when main thread ends
                t.start();
            }
        } catch (IOException e) {
            System.err.println("Server error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
