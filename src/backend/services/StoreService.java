package backend.services;

import backend.domain.*;
import backend.repository.CardsRepository;

import java.util.*;

/**
 * Facade: coordinates repository + discount strategies + in-memory cart.
 */
public class StoreService {

    private final CardsRepository repo;
    private final DiscountFactory discountFactory = new DiscountFactory();
    private final Map<Long, CartItem> cart = new LinkedHashMap<>();

    public StoreService(CardsRepository repo) {
        this.repo = repo;
    }

    public List<Card> listCards() {
        return repo.findAll();
    }

    public void addToCart(Long cardId, int quantity) {
        Card card = repo.findById(cardId)
                .orElseThrow(() -> new NoSuchElementException("Card not found: " + cardId));
        cart.compute(card.getId(), (id, existing) -> {
            if (existing == null) return new CartItem(card, quantity);
            existing.quantity += quantity;
            return existing;
        });
    }

    public CheckoutResult checkout() {
        if (cart.isEmpty()) return new CheckoutResult(List.of(), 0.0);
        List<PricedItem> items = new ArrayList<>();
        double total = 0.0;

        for (CartItem ci : cart.values()) {
            DiscountStrategy strategy = discountFactory.from(ci.card.getRarity());
            double discountedUnit = strategy.apply(ci.card);
            double line = round2(discountedUnit * ci.quantity);
            items.add(new PricedItem(
                    ci.card.getId(), ci.card.getName(), ci.card.getRarity().name(),
                    ci.quantity, ci.card.getPrice(), discountedUnit, line
            ));
            total += line;
        }
        total = round2(total);
        cart.clear();
        return new CheckoutResult(items, total);
    }

    // ====== inner helper structures ======

    private static class CartItem {
        final Card card;
        int quantity;
        CartItem(Card c, int q) { this.card = c; this.quantity = q; }
    }

    public record PricedItem(Long cardId, String name, String rarity,
                             int quantity, double originalUnitPrice,
                             double discountedUnitPrice, double lineTotal) {}

    public record CheckoutResult(List<PricedItem> items, double total) {}

    private static double round2(double v) { return Math.round(v * 100.0) / 100.0; }
}