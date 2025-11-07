package backend.domain;

/**
 * Factory Method: creates the proper strategy for a rarity.
 */
public class DiscountFactory {

    /**
     * If a rarity does not have an explicit strategy (e.g., COMMON),
     * default to "no special discount" (e.g., 5% baseline).
     */
    public DiscountStrategy from(Rarity rarity) {
        return switch (rarity) {
            case RARE -> new RareDiscount();
            case ULTRA_RARE -> new UltraRareDiscount();
            case COMMON -> (card) -> round2(card.getPrice() * 0.95); // baseline 5%
        };
    }

    private double round2(double v) { return Math.round(v * 100.0) / 100.0; }
}