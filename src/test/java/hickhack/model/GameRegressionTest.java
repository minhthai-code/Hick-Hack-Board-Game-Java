package hickhack.model;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.Map;
import java.util.Random;
import org.junit.jupiter.api.Test;

class GameRegressionTest {

    private Deck emptyDeck() {
        Deck deck = new Deck(new Random(42));

        while (!deck.isEmpty()) {
            deck.draw();
        }

        return deck;
    }

    @Test
    void sameCardCanBeRecycledAcrossMultipleRounds() {
        Player alice = new Player("Alice");
        Card bird = new Card(Card.Type.BIRD, 4, "Red");

        alice.addCard(bird);

        GameState game = new GameState(List.of(alice));

        game.playCard(alice, 0);
        game.finishRound(Map.of());

        Deck deck = emptyDeck();

        // Repeat the discard -> deck -> hand -> play cycle.
        for (int round = 0; round < 3; round++) {

            assertEquals(1, game.reshuffleDiscardInto(deck));

            assertTrue(game.getDiscardPile().isEmpty());
            assertEquals(1, deck.remaining());

            Card recycled = deck.draw();
            assertSame(bird, recycled);

            alice.addCard(recycled);
            game.verifyCardConservation();

            assertSame(bird, game.playCard(alice, 0));

            game.finishRound(Map.of());

            assertEquals(List.of(bird),
                    game.getDiscardPile());

            game.verifyCardConservation();
        }
    }

    @Test
    void emptyDeckAndEmptyDiscardCannotCreateCards() {
        Player alice = new Player("Alice");
        GameState game = new GameState(List.of(alice));

        Deck deck = emptyDeck();

        assertEquals(0, deck.remaining());
        assertTrue(game.getDiscardPile().isEmpty());

        int recycled = game.reshuffleDiscardInto(deck);

        assertEquals(0, recycled);
        assertEquals(0, deck.remaining());
        assertTrue(game.getDiscardPile().isEmpty());

        assertThrows(IllegalStateException.class,
                deck::draw);

        game.verifyCardConservation();
    }

    @Test
    void duplicateBetweenDeckAndHandIsDetected() {
        Player alice = new Player("Alice");
        Card bird = new Card(Card.Type.BIRD, 5, "Blue");

        alice.addCard(bird);

        GameState game = new GameState(List.of(alice));

        game.playCard(alice, 0);
        game.finishRound(Map.of());

        Deck deck = emptyDeck();

        assertEquals(1, game.reshuffleDiscardInto(deck));
        game.verifyCardConservation();

        // Simulate a bug: add the same card to hand
        // without removing it from the draw deck.
        alice.addCard(bird);

        assertEquals(1, deck.remaining());

        assertThrows(IllegalStateException.class,
                game::verifyCardConservation);
    }
}
