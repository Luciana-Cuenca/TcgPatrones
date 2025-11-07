package backend.domain;

public class RareDiscount implements DiscountStrategy {
    @Override
    public double apply(Card card) {
        // Example: 10% discount for RARE
        return round2(card.getPrice() * 0.90);
    }
}