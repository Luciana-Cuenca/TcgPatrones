package backend.dto;

import java.util.List;

public class CheckoutResponse {
    public static class Item {
        public Long cardId;
        public String name;
        public String rarity;
        public int quantity;
        public double originalUnitPrice;
        public double discountedUnitPrice;
        public double lineTotal;
    }

    private final List<Item> items;
    private final double total;

    public CheckoutResponse(List<Item> items, double total) {
        this.items = items; this.total = total;
    }

    public List<Item> getItems() { return items; }
    public double getTotal() { return total; }
}