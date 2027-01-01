package hickhack.controller;

import hickhack.model.Card;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Tracks which cards one player has selected for the current round. */
public final class CardSelection {

    private final List<Card> hand;
    private final int required;
    private final List<Card> selected = new ArrayList<>();

    /**
     * Starts an empty selection.
     *
     * @param hand the cards the player can choose from
     * @param cardsPerRound the number of cards to select
     */
    public CardSelection(List<Card> hand, int cardsPerRound) {
        if (cardsPerRound < 1) {
            throw new IllegalArgumentException("At least one card must be selected");
        }
        this.hand = List.copyOf(hand);
        this.required = Math.min(cardsPerRound, this.hand.size());
    }

    /**
     * Selects a card, or removes it if it is already selected.
     *
     * @param card a card from the hand
     * @return the reason why the card cannot be selected, or empty if the change was made
     */
    public Optional<String> toggle(Card card) {
        // Card has no equals method, so two equal-looking cards stay distinct.
        if (!hand.contains(card)) {
            throw new IllegalArgumentException("The card is not in this hand");
        }
        if (selected.remove(card)) {
            return Optional.empty();
        }
        if (selected.size() == required) {
            return Optional.of("Only " + required + (required == 1 ? " card" : " cards") + " per round!");
        }
        if (selected.stream().anyMatch(other -> isBirdAndFoxOfSameColor(other, card))) {
            return Optional.of("A fox and a bird of the same color? That ends badly!");
        }
        selected.add(card);
        return Optional.empty();
    }

    private static boolean isBirdAndFoxOfSameColor(Card first, Card second) {
        boolean birdAndFox =
                first.isBird() && second.getType() == Card.Type.FOX
                        || second.isBird() && first.getType() == Card.Type.FOX;
        return birdAndFox && first.getColor().equals(second.getColor());
    }

    /** Returns whether the card is selected. */
    public boolean contains(Card card) {
        return selected.contains(card);
    }

    /** Returns whether enough cards are selected. */
    public boolean isComplete() {
        return selected.size() == required;
    }

    /** Returns the number of cards to select. */
    public int required() {
        return required;
    }

    /** Returns the selected cards in selection order. */
    public List<Card> cards() {
        return List.copyOf(selected);
    }
}
