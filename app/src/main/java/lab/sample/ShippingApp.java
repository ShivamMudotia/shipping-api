package lab.sample;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

public final class ShippingApp {
    public static void main(String[] args) throws IOException {
        int port = Integer.parseInt(System.getenv().getOrDefault("PORT", "8080"));
        start(new InetSocketAddress(port));
    }

    static HttpServer start(InetSocketAddress address) throws IOException {
        HttpServer server = HttpServer.create(address, 0);
        server.createContext("/", ShippingApp::handle);
        server.start();
        return server;
    }

    private static void handle(HttpExchange exchange) throws IOException {
        try {
            String path = exchange.getRequestURI().getPath();
            if (!"GET".equals(exchange.getRequestMethod())) {
                exchange.getResponseHeaders().set("Allow", "GET");
                send(exchange, 405, "Method not allowed");
            } else if ("/health".equals(path)) {
                send(exchange, 200, "OK");
            } else if (path.startsWith("/quote/")) {
                respond(exchange, path);
            } else {
                send(exchange, 404, "Not found");
            }
        } finally {
            exchange.close();
        }
    }

    private static final int BAND_GRAMS = 500;
    private static final int BASE_CENTS = 400;
    private static final int EXTRA_BAND_CENTS = 150;
    private static final int MAX_GRAMS = 20_000;

    private static void respond(HttpExchange exchange, String path) throws IOException {
        int grams;
        try {
            grams = Integer.parseInt(path.substring("/quote/".length()));
        } catch (NumberFormatException e) {
            send(exchange, 400, "Weight must be an integer");
            return;
        }
        if (grams < 1 || grams > MAX_GRAMS) {
            send(exchange, 400, "Weight must be between 1 and 20000 grams");
            return;
        }
        int quote = BASE_CENTS + ((grams - 1) / BAND_GRAMS) * EXTRA_BAND_CENTS;
        send(exchange, 200, Integer.toString(quote));
    }

    private static void send(HttpExchange exchange, int status, String message) throws IOException {
        byte[] body = (message + "\n").getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "text/plain; charset=utf-8");
        exchange.sendResponseHeaders(status, body.length);
        exchange.getResponseBody().write(body);
    }
}
