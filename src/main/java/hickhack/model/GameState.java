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

    public GameState(List<Player> players) {
        Objects.requireNonNull(players);

        if (players.isEmpty()) {
            throw new IllegalArgumentException("No players");
        }

        for (Player player : players) {
            Objects.requireNonNull(player);

            if (!this.players.add(player)) {
                throw new IllegalArgumentException(
                        "Duplicate player");
            }
        }
    }

    public Card playCard(Player player, int handIndex) {
        Objects.requireNonNull(player);

        if (!players.contains(player)) {
            throw new IllegalArgumentException("Unknown player");
        }

        List<Card> hand = player.getHand();

        if (handIndex < 0 || handIndex >= hand.size()) {
            throw new IllegalArgumentException(
                    "Invalid card index");
        }

        Card card = hand.get(handIndex);

        if (trackedCards.contains(card)) {
            throw new IllegalStateException(
                    "Card already played");
        }

        Card played = player.playCard(handIndex);

        trackedCards.add(played);
        playedCards.add(played);

        return played;
    }

    /**
     * Finalizes every played card.
     * Captured birds go to a Fox player's score pile.
     * All other played cards go to the discard pile.
     */
    public void finishRound(Map<Card, Player> capturedBy) {
        Objects.requireNonNull(capturedBy);

        // Validate before changing any card destination.
        for (Map.Entry<Card, Player> entry
                : capturedBy.entrySet()) {

            Card card = Objects.requireNonNull(entry.getKey());
            Player captor = Objects.requireNonNull(
                    entry.getValue());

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

    public List<Card> getDiscardPile() {
        return List.copyOf(discardPile);
    }

    public List<Card> getPlayedCards() {
        return List.copyOf(playedCards);
    }

    /**
     * Checks every card tracked since it was played.
     * Each must exist in exactly one location.
     */
    public void verifyCardConservation() {
        Map<Card, Integer> counts = new IdentityHashMap<>();

        for (Card card : playedCards) {
            countTracked(counts, card);
        }

        for (Card card : discardPile) {
            countTracked(counts, card);
        }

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

        for (Card card : trackedCards) {
            if (counts.getOrDefault(card, 0) != 1) {
                throw new IllegalStateException(
                        "Card missing or duplicated");
            }
        }
    }

    private void countTracked(
            Map<Card, Integer> counts, Card card) {

        if (trackedCards.contains(card)) {
            counts.merge(card, 1, Integer::sum);
        }
    }
}
