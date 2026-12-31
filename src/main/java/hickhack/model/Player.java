package hickhack.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public final class Player {
    private final String name;
    private final List<Card> hand = new ArrayList<>();
    private final List<Object> scorePile = new ArrayList<>();

    public Player(String name) {
        Objects.requireNonNull(name, "Player name cannot be null");
        if (name.isBlank()) {
            throw new IllegalArgumentException("Player name cannot be blank");
        }
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public List<Card> getHand() {
        return Collections.unmodifiableList(hand);
    }

    public List<Object> getScorePile() {
        return Collections.unmodifiableList(scorePile);
    }

    public void addCard(Card card) {
        hand.add(Objects.requireNonNull(card, "Card cannot be null"));
    }

    public Card playCard(int index) {
        if (index < 0 || index >= hand.size()) {
            throw new IllegalArgumentException("Invalid card index");
        }
        return hand.remove(index);
    }

    public void addToScore(Object item) {
        if (!(item instanceof Card) && !(item instanceof CornCube)) {
            throw new IllegalArgumentException("Invalid scoring item");
        }
        scorePile.add(item);
    }

    public int calculateScore() {
        int total = 0;

        for (Object item : scorePile) {
            if (item instanceof Card card) {
                total += card.getValue();
            } else if (item instanceof CornCube cube) {
                total += cube.getPoints();
            }
        }

        return total;
    }

    @Override
    public String toString() {
        return name + " (Score: " + calculateScore() + ")";
    }
}
