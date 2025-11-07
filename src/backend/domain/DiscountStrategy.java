package backend.domain;

/**
 * Strategy: discount per rarity.
 */
public interface DiscountStrategy {
    /**
     * Returns the discounted unit price for the given card.
     */
    double apply(Card card);

    default double round2(double v) { return Math.round(v * 100.0) / 100.0; }
}