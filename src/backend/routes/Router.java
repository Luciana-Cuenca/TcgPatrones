package backend.routes;

import backend.controllers.CardsController;
import backend.services.StoreService;

import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpExchange;

import java.io.*;
import java.net.URLConnection;
import java.nio.charset.StandardCharsets;

/**
 * Very small router: mounts API endpoints and a static file server.
 * Serves /src/frontend/index.html and /src/frontend/dist/* from disk.
 */
public class Router {

    private final CardsController cardsController;

    public Router(StoreService store) {
        this.cardsController = new CardsController(store);
    }

    public void mount(HttpServer server) {
        // API
        server.createContext("/api/cards", this::cards);
        server.createContext("/api/cart/add", this::cartAdd);
        server.createContext("/api/cart/pay", this::cartPay);

        // Static (index.html + dist/*.js)
        server.createContext("/", this::staticFiles);
    }

    // ===== API handlers =====
    private void cards(HttpExchange ex) throws IOException { cardsController.handleListCards(ex); }
    private void cartAdd(HttpExchange ex) throws IOException { cardsController.handleAddToCart(ex); }
    private void cartPay(HttpExchange ex) throws IOException { cardsController.handlePay(ex); }

    // ===== Static file server =====
    private void staticFiles(HttpExchange ex) throws IOException {
        String path = ex.getRequestURI().getPath();
        if (path.equals("/")) path = "/index.html";

        File root = new File("src/frontend"); // serve from project source (easy dev)
        File candidate = new File(root, path.replaceFirst("^/+", ""));

        if (!candidate.getCanonicalPath().startsWith(root.getCanonicalPath()) || !candidate.exists() || candidate.isDirectory()) {
            // fallback to index.html
            candidate = new File(root, "index.html");
            if (!candidate.exists()) { ex.sendResponseHeaders(404, -1); return; }
        }

        String mime = URLConnection.guessContentTypeFromName(candidate.getName());
        if (mime == null) mime = defaultMime(candidate.getName());
        byte[] body = readAllBytes(candidate);

        ex.getResponseHeaders().add("Content-Type", mime);
        ex.sendResponseHeaders(200, body.length);
        try (OutputStream os = ex.getResponseBody()) { os.write(body); }
    }

    private static String defaultMime(String name) {
        if (name.endsWith(".js")) return "application/javascript; charset=utf-8";
        if (name.endsWith(".css")) return "text/css; charset=utf-8";
        if (name.endsWith(".html")) return "text/html; charset=utf-8";
        return "application/octet-stream";
    }

    private static byte[] readAllBytes(File file) throws IOException {
        try (InputStream is = new FileInputStream(file)) {
            return is.readAllBytes();
        }
    }
}