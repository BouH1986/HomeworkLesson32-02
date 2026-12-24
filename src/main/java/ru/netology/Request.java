package ru.netology;

public class Request {
    private final String method; // GET, POST, ...
    private final String path;   // /messages, /classic.html
    private final String body;   // пока заглушка, настоящее тело появится позже

    public Request(String method, String path, String body) {
        this.method = method;
        this.path = path;
        this.body = body;
    }

    public String getMethod() {
        return method;
    }

    public String getPath() {
        return path;
    }

    public String getBody() {
        return body;
    }

    @Override
    public String toString() {
        return "method='" + method + "'\n" +
                "path='" + path + "'\n" +
                "body='" + body + "'";
    }
}