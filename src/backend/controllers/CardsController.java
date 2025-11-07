package backend.controllers;

import backend.services.StoreService;
import backend.dto.AddToCartRequest;
import backend.dto.CheckoutResponse;

import com.google.gson.Gson;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

/**
 * Thin controller delegating to the Facade (StoreService).
 */
public class CardsController {
    private final StoreService store;
    private final Gson gson = new Gson();

    public CardsController(StoreService store) {
        this.store = store;
    }

    public void handleListCards(HttpExchange ex) throws IOException {
        if (!"GET".equalsIgnoreCase(ex.getRequestMethod())) {
            ex.sendResponseHeaders(405, -1); // Method Not Allowed
            return;
        }
        var json = gson.toJson(store.listCards());
        byte[] body = json.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().add("Content-Type", "application/json; charset=utf-8");
        ex.sendResponseHeaders(200, body.length);
        try (OutputStream os = ex.getResponseBody()) { os.write(body); }
    }

    public void handleAddToCart(HttpExchange ex) throws IOException {
        if (!"POST".equalsIgnoreCase(ex.getRequestMethod())) {
            ex.sendResponseHeaders(405, -1);
            return;
        }
        try (var reader = new InputStreamReader(ex.getRequestBody(), StandardCharsets.UTF_8)) {
            AddToCartRequest req = gson.fromJson(reader, AddToCartRequest.class);
            int qty = Math.max(1, req.getQuantity());
            store.addToCart(req.getCardId(), qty);
        } catch (Exception e) {
            ex.sendResponseHeaders(400, -1);
            return;
        }
        ex.sendResponseHeaders(200, -1);
    }

    public void handlePay(HttpExchange ex) throws IOException {
        if (!"POST".equalsIgnoreCase(ex.getRequestMethod())) {
            ex.sendResponseHeaders(405, -1);
            return;
        }
        var result = store.checkout();

        // Map Facade result to transport response
        var items = result.items().stream().map(pi -> {
            var it = new CheckoutResponse.Item();
            it.cardId = pi.cardId();
            it.name = pi.name();
            it.rarity = pi.rarity();
            it.quantity = pi.quantity();
            it.originalUnitPrice = pi.originalUnitPrice();
            it.discountedUnitPrice = pi.discountedUnitPrice();
            it.lineTotal = pi.lineTotal();
            return it;
        }).toList();

        var resp = new CheckoutResponse(items, result.total());
        byte[] body = gson.toJson(resp).getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().add("Content-Type", "application/json; charset=utf-8");
        ex.sendResponseHeaders(200, body.length);
        try (OutputStream os = ex.getResponseBody()) { os.write(body); }
    }
}