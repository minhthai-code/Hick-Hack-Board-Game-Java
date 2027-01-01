package hickhack.model;

import java.util.IdentityHashMap;
import java.util.Set;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Random;

public final class Deck {

    private static final String[] COLORS = {
        "Red", "Blue", "Green",
        "Yellow", "Purple", "Orange"
    };

    private final List<Card> cards = new ArrayList<>();
    private final Random random;

    public Deck() {
        this(new Random());
    }

    public Deck(Random random) {
        this.random = Objects.requireNonNull(random);
        initializeDeck();
        shuffle();
    }

    private void initializeDeck() {
        for (String color : COLORS) {

            // Two Bird cards of value 3 and two of value 4
            for (int i = 0; i < 2; i++) {
                cards.add(new Card(Card.Type.BIRD, 3, color));
                cards.add(new Card(Card.Type.BIRD, 4, color));
            }

            // One Bird card of value 5 and one of value 6
            cards.add(new Card(Card.Type.BIRD, 5, color));
            cards.add(new Card(Card.Type.BIRD, 6, color));

            // Three Fox cards
            for (int value = 4; value <= 6; value++) {
                cards.add(new Card(Card.Type.FOX, value, color));
            }

            // One Fleeing Bird card
            cards.add(new Card(Card.Type.FLEEING_BIRD, -2, color));
        }
    }

    public void shuffle() {
        Collections.shuffle(cards, random);
    }

    public Card draw() {
        if (cards.isEmpty()) {
            throw new IllegalStateException("Deck is empty");
        }
        return cards.remove(cards.size() - 1);
    }

    public int remaining() {
        return cards.size();
    }

    public boolean isEmpty() {
        return cards.isEmpty();
    }

    /**
     * Refills an exhausted deck using discarded cards.
     * GameState is responsible for removing cards from discard.
     */
    void refillFromDiscard(List<Card> discarded) {
        Objects.requireNonNull(discarded);

        if (!cards.isEmpty()) {
            throw new IllegalStateException(
                    "Cannot refill a non-empty deck");
        }

        Set<Card> unique =
                Collections.newSetFromMap(new IdentityHashMap<>());

        for (Card card : discarded) {
            Objects.requireNonNull(card);

            if (!unique.add(card)) {
                throw new IllegalArgumentException(
                        "Duplicate card in discard pile");
            }
        }

        cards.addAll(discarded);
        shuffle();
    }

    List<Card> cardsSnapshot() {
        return List.copyOf(cards);
    }

}
