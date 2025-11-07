package backend.repository;

import backend.domain.Card;
import backend.domain.Rarity;

import java.util.*;

/**
 * Repository: abstracts data access (in-memory for demo).
 */
public class CardsRepository {

    private final List<Card> cards = new ArrayList<>();

    public CardsRepository() {
        seed();
    }

    private void seed() {
        cards.add(new Card(1L, "Pikachu", Rarity.COMMON, 5.00));
        cards.add(new Card(2L, "Charizard", Rarity.ULTRA_RARE, 120.00));
        cards.add(new Card(3L, "Bulbasaur", Rarity.COMMON, 4.50));
        cards.add(new Card(4L, "Mewtwo", Rarity.RARE, 35.00));
        cards.add(new Card(5L, "Gyarados", Rarity.RARE, 40.00));
    }

    public List<Card> findAll() {
        return Collections.unmodifiableList(cards);
    }

    public Optional<Card> findById(Long id) {
        return cards.stream().filter(c -> c.getId().equals(id)).findFirst();
    }
}