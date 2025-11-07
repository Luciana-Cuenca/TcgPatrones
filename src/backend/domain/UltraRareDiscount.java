package backend.domain;

public class UltraRareDiscount implements DiscountStrategy {
    @Override
    public double apply(Card card) {
        // Example: 15% discount for ULTRA_RARE
        return round2(card.getPrice() * 0.85);
    }
}