package ru.netology;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;

public class Main {
    private static final int PORT = 9999;
    private static final int POOL_SIZE = 64;

    public static void main(String[] args) {
        final var server = new Server(POOL_SIZE);
        server.addHandler("GET", "/classic.html", new Handler() {
            public void handle(Request request, BufferedOutputStream responseStream) {
                try {
                    responseStream.write((
                            "HTTP/1.1 200 \r\n" +
                                    "Content-Length: 0\r\n" +
                                    "Connection: close\r\n" +
                                    "\r\n"
                    ).getBytes());
                } catch (IOException e) {
                    System.out.println(e.getMessage());
                }
            }
        });
        try {
            server.listen(PORT);
        } catch (IOException e) {
            System.err.println("Server NOT started: " + e.getMessage());
        }
    }
}