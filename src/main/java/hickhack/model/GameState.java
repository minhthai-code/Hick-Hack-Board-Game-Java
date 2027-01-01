package hickhack.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

public final class GameState {

    private final Set<Player> players =
            Collections.newSetFromMap(new IdentityHashMap<>());

    private final Set<Card> trackedCards =
            Collections.newSetFromMap(new IdentityHashMap<>());

    private final List<Card> playedCards = new ArrayList<>();
    private final List<Card> discardPile = new ArrayList<>();

    // Tracks the deck after discarded cards are reshuffled into it.
    private Deck reshuffledDeck;

    public GameState(List<Player> players) {
        Objects.requireNonNull(players, "Players cannot be null");

        if (players.isEmpty()) {
            throw new IllegalArgumentException("No players");
        }

        for (Player player : players) {
            Objects.requireNonNull(player, "Player cannot be null");

            if (!this.players.add(player)) {
                throw new IllegalArgumentException(
                        "Duplicate player");
            }
        }
    }

    /**
     * Removes a card from the player's hand
     * and registers it as a played card.
     */
    public Card playCard(Player player, int handIndex) {
        Objects.requireNonNull(player, "Player cannot be null");

        if (!players.contains(player)) {
            throw new IllegalArgumentException(
                    "Unknown player");
        }

        List<Card> hand = player.getHand();

        if (handIndex < 0 || handIndex >= hand.size()) {
            throw new IllegalArgumentException(
                    "Invalid card index");
        }

        // Check existing tracked cards before changing state.
        // Previously discarded cards may legally be played again
        // after being reshuffled and drawn.
        verifyCardConservation();

        Card played = player.playCard(handIndex);

        trackedCards.add(played);
        playedCards.add(played);

        return played;
    }

    /**
     * Finishes the current round.
     *
     * Captured Bird cards go to the capturing player's
     * score pile. All other played cards are discarded.
     */
    public void finishRound(Map<Card, Player> capturedBy) {
        Objects.requireNonNull(
                capturedBy, "Capture results cannot be null");

        // Validate all capture results before changing state.
        for (Map.Entry<Card, Player> entry :
                capturedBy.entrySet()) {

            Card card = Objects.requireNonNull(
                    entry.getKey(), "Captured card cannot be null");

            Player captor = Objects.requireNonNull(
                    entry.getValue(), "Captor cannot be null");

            if (!playedCards.contains(card)) {
                throw new IllegalArgumentException(
                        "Captured card was not played");
            }

            if (!players.contains(captor)) {
                throw new IllegalArgumentException(
                        "Unknown capturing player");
            }

            if (card.getType() == Card.Type.FOX) {
                throw new IllegalArgumentException(
                        "Fox cards cannot be captured");
            }
        }

        verifyCardConservation();

        // Move every played card to exactly one destination.
        for (Card card : playedCards) {
            Player captor = capturedBy.get(card);

            if (captor != null) {
                captor.addToScore(card);
            } else {
                discardPile.add(card);
            }
        }

        playedCards.clear();

        verifyCardConservation();
    }

    /**
     * HHD-022:
     * Moves cards from the discard pile into an empty deck.
     *
     * Captured cards are never reshuffled because they
     * remain in the players' score piles.
     *
     * @return the number of cards moved into the deck
     */
    public int reshuffleDiscardInto(Deck deck) {
        Objects.requireNonNull(
                deck, "Deck cannot be null");

        if (!deck.isEmpty()) {
            throw new IllegalStateException(
                    "Deck must be empty before reshuffling");
        }

        // Continue using the same deck after its first refill.
        if (reshuffledDeck != null && reshuffledDeck != deck) {
            throw new IllegalArgumentException(
                    "A different deck is already being tracked");
        }

        verifyCardConservation();

        // Nothing to recycle.
        if (discardPile.isEmpty()) {
            return 0;
        }

        int moved = discardPile.size();

        // Deck validates the cards and shuffles them.
        deck.refillFromDiscard(discardPile);

        // Record the deck before verifying card conservation.
        reshuffledDeck = deck;

        // Remove cards from discard after transferring them.
        discardPile.clear();

        verifyCardConservation();

        return moved;
    }

    /**
     * Returns a read-only snapshot of discarded cards.
     */
    public List<Card> getDiscardPile() {
        return List.copyOf(discardPile);
    }

    /**
     * Returns a read-only snapshot of cards awaiting
     * end-of-round resolution.
     */
    public List<Card> getPlayedCards() {
        return List.copyOf(playedCards);
    }

    /**
     * Verifies that every tracked card exists in
     * exactly one location:
     *
     * - Played cards
     * - Discard pile
     * - Player hand
     * - Player score pile
     * - Reshuffled deck
     *
     * Each tracked card must appear exactly once.
     */
    public void verifyCardConservation() {

        Map<Card, Integer> counts = new IdentityHashMap<>();

        // Cards still awaiting resolution.
        for (Card card : playedCards) {
            countTracked(counts, card);
        }

        // Cards discarded after a completed round.
        for (Card card : discardPile) {
            countTracked(counts, card);
        }

        // Cards in player hands and score piles.
        for (Player player : players) {

            for (Card card : player.getHand()) {
                countTracked(counts, card);
            }

            for (Object item : player.getScorePile()) {
                if (item instanceof Card card) {
                    countTracked(counts, card);
                }
            }
        }

        // HHD-022: Include recycled cards currently in the deck.
        if (reshuffledDeck != null) {

            for (Card card : reshuffledDeck.cardsSnapshot()) {
                countTracked(counts, card);
            }
        }

        // Every tracked card must exist in exactly one place.
        for (Card card : trackedCards) {

            if (counts.getOrDefault(card, 0) != 1) {
                throw new IllegalStateException(
                        "Card missing or duplicated");
            }
        }
    }

    /**
     * Counts a card using object identity.
     * Two distinct cards with the same color and value
     * must still be treated as different physical cards.
     */
    private void countTracked(
            Map<Card, Integer> counts,
            Card card) {

        if (trackedCards.contains(card)) {
            counts.merge(card, 1, Integer::sum);
        }
    }
}
