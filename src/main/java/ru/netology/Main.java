package ru.netology;

import java.io.*;
import java.util.logging.Handler;

public class Main {
    private static final int PORT = 9999;
    private static final int POOL_SIZE = 64;

    public static void main(String[] args) {
        final var server = new Server(POOL_SIZE);
        try {
            server.listen(PORT);
        } catch (IOException e) {
            System.err.println("Server NOT started: " + e.getMessage());
        }
    }
}