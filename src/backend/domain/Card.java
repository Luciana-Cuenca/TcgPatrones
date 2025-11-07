package backend.domain;

public class Card {
    private Long id;
    private String name;
    private Rarity rarity;
    private double price;

    public Card(Long id, String name, Rarity rarity, double price) {
        this.id = id;
        this.name = name;
        this.rarity = rarity;
        this.price = price;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public Rarity getRarity() { return rarity; }
    public double getPrice() { return price; }
}