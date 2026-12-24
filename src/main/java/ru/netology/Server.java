package ru.netology;

import java.io.BufferedOutputStream;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Server {
    private final List<String> validPaths = List.of("/index.html", "/spring.svg", "/spring.png", "/resources.html", "/styles.css", "/app.js", "/links.html", "/forms.html", "/classic.html", "/events.html", "/events.js");
    private ServerSocket serverSocket;
    private final ExecutorService pool;
    private final ConcurrentHashMap<String, ConcurrentHashMap<String, Handler>> handlersMap = new ConcurrentHashMap<>();

    public Server(int poolSize) {
        this.pool = Executors.newFixedThreadPool(poolSize);
    }

    public void listen(int port) throws IOException {
        serverSocket = new ServerSocket(port);
        System.out.println("Server is started on port: " + port);
        while (true) {
            try {
                final var socket = serverSocket.accept();
                pool.submit(() -> handleClient(socket));
            } catch (IOException ex) {
                System.out.println(ex.getMessage());
            }
        }
    }

    private void handleClient(Socket socket) {
        try (final var in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             final var out = new BufferedOutputStream(socket.getOutputStream())) {
            // read only request line for simplicity
            // must be in form GET /path HTTP/1.1
            final var requestLine = in.readLine();
            System.out.println(requestLine);
            if (requestLine == null) {
                //клиент закрыл соединение, не отправив запрос
                return;
            }
            final var parts = requestLine.split(" ");
            //мой объект

            if (parts.length != 3) {
                // just close socket
                return;
            }
            //добавляем части в класс
            Request request = new Request(parts[0], parts[1], parts[2]);

            final var path = parts[1];

            //проверяем хендлер
            Handler handler = getHandler(parts[0], path);
            if (handler != null) {
                handler.handle(request, out);
                return;
            }

            if (!validPaths.contains(path)) {
                out.write((
                        "HTTP/1.1 404 Not Found\r\n" +
                                "Content-Length: 0\r\n" +
                                "Connection: close\r\n" +
                                "\r\n"
                ).getBytes());
                out.flush();
                return;
            }

            final var filePath = Path.of(".", "public", path);
            final var mimeType = Files.probeContentType(filePath);

            // special case for classic
//            if (path.equals("/classic.html")) {
//                final var template = Files.readString(filePath);
//                final var content2 = template.replace(
//                        "{time}",
//                        LocalDateTime.now().toString()
//                );
//                System.out.println(content2);
//                final var content = template.replace(
//                        "{time}",
//                        LocalDateTime.now().toString()
//                ).getBytes();
//                out.write((
//                        "HTTP/1.1 200 OK\r\n" +
//                                "Content-Type: " + mimeType + "\r\n" +
//                                "Content-Length: " + content.length + "\r\n" +
//                                "Connection: close\r\n" +
//                                "\r\n"
//                ).getBytes());
//                out.write(content);
//                out.flush();
//                return;
//            }


            final var length = Files.size(filePath);
            out.write((
                    "HTTP/1.1 200 OK\r\n" +
                            "Content-Type: " + mimeType + "\r\n" +
                            "Content-Length: " + length + "\r\n" +
                            "Connection: close\r\n" +
                            "\r\n"
            ).getBytes());
            Files.copy(filePath, out);
            out.flush();
        } catch (IOException ex) {
            System.out.println(ex.getMessage());
        }
    }

    public void addHandler(String method, String path, Handler handler) {
        if (!handlersMap.containsKey(method)) {
            handlersMap.put(method, new ConcurrentHashMap<>());
        }
        handlersMap.get(method).put(path, handler);
    }

    public Handler getHandler(String method, String path) {
        if (handlersMap.get(method) != null) {
            return handlersMap.get(method).get(path);
        } else {
            return null;
        }
    }
}
