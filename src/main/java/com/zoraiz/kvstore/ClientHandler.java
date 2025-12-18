package com.zoraiz.kvstore;

import java.io.*;
import java.net.Socket;

public final class ClientHandler implements Runnable {

    private final Socket socket;
    private final KeyValueStore store;

    public ClientHandler(Socket socket, KeyValueStore store) {
        this.socket = socket;
        this.store = store;
    }

    @Override
    public void run() {
        try (
            BufferedReader in = new BufferedReader(
                    new InputStreamReader(socket.getInputStream()));
            BufferedWriter out = new BufferedWriter(
                    new OutputStreamWriter(socket.getOutputStream()))
        ) {
            out.write("+OK Redis-lite ready\r\n");
            out.flush();

            String line;
            while ((line = in.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) {
                    continue;
                }

                String response = handleCommand(line);
                out.write(response);
                out.write("\r\n");
                out.flush();
            }
        } catch (IOException e) {
            // Client disconnected or error — normal for TCP servers
        } finally {
            try {
                socket.close();
            } catch (IOException ignored) {}
        }
    }

    private String handleCommand(String line) {
        String[] parts = line.split("\\s+");
        String cmd = parts[0].toUpperCase();

        try {
            switch (cmd) {
                case "SET":
                    return handleSet(parts);
                case "GET":
                    return handleGet(parts);
                case "DEL":
                    return handleDel(parts);
                case "EXPIRE":
                    return handleExpire(parts);
                case "TTL":
                    return handleTtl(parts);
                case "QUIT":
                    return "+OK";
                default:
                    return "-ERR unknown command";
            }
        } catch (Exception e) {
            return "-ERR " + e.getMessage();
        }
    }

    private String handleSet(String[] parts) {
        if (parts.length < 3) {
            return "-ERR usage: SET key value [EX seconds]";
        }

        String key = parts[1];
        String value = parts[2];
        Long exSeconds = null;

        if (parts.length == 5) {
            if (!parts[3].equalsIgnoreCase("EX")) {
                return "-ERR usage: SET key value [EX seconds]";
            }
            exSeconds = Long.parseLong(parts[4]);
        }

        store.set(key, value, exSeconds);
        return "+OK";
    }

    private String handleGet(String[] parts) {
        if (parts.length != 2) {
            return "-ERR usage: GET key";
        }

        String value = store.get(parts[1]);
        if (value == null) {
            return "$-1";
        }
        return value;
    }

    private String handleDel(String[] parts) {
        if (parts.length != 2) {
            return "-ERR usage: DEL key";
        }
        return Integer.toString(store.del(parts[1]));
    }

    private String handleExpire(String[] parts) {
        if (parts.length != 3) {
            return "-ERR usage: EXPIRE key seconds";
        }

        long seconds = Long.parseLong(parts[2]);
        return Integer.toString(store.expire(parts[1], seconds));
    }

    private String handleTtl(String[] parts) {
        if (parts.length != 2) {
            return "-ERR usage: TTL key";
        }

        return Long.toString(store.ttl(parts[1]));
    }
}
