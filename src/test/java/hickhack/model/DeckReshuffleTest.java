package hickhack.model;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.Map;
import java.util.Random;
import org.junit.jupiter.api.Test;

class DeckReshuffleTest {

    private Deck emptyDeck() {
        Deck deck = new Deck(new Random(42));

        while (!deck.isEmpty()) {
            deck.draw();
        }

        return deck;
    }

    @Test
    void exhaustedDeckRecyclesDiscardedCards() {
        Player alice = new Player("Alice");
        Player bob = new Player("Bob");

        Card bird = new Card(Card.Type.BIRD, 3, "Red");
        Card fox = new Card(Card.Type.FOX, 4, "Red");

        alice.addCard(bird);
        bob.addCard(fox);

        GameState game = new GameState(List.of(alice, bob));

        game.playCard(alice, 0);
        game.playCard(bob, 0);
        game.finishRound(Map.of());

        Deck deck = emptyDeck();

        assertEquals(2, game.reshuffleDiscardInto(deck));
        assertEquals(2, deck.remaining());
        assertTrue(game.getDiscardPile().isEmpty());

        game.verifyCardConservation();
    }

    @Test
    void capturedBirdIsNotReshuffled() {
        Player alice = new Player("Alice");
        Player bob = new Player("Bob");

        Card bird = new Card(Card.Type.BIRD, 5, "Blue");
        Card fox = new Card(Card.Type.FOX, 6, "Blue");

        alice.addCard(bird);
        bob.addCard(fox);

        GameState game = new GameState(List.of(alice, bob));

        game.playCard(alice, 0);
        game.playCard(bob, 0);
        game.finishRound(Map.of(bird, bob));

        Deck deck = emptyDeck();

        assertEquals(1, game.reshuffleDiscardInto(deck));

        Card recycled = deck.draw();
        assertSame(fox, recycled);
        bob.addCard(recycled);

        assertEquals(List.of(bird), bob.getScorePile());
        assertEquals(5, bob.calculateScore());

        game.verifyCardConservation();
    }

    @Test
    void nonEmptyDeckCannotBeRefilled() {
        Player alice = new Player("Alice");

        Card bird = new Card(Card.Type.BIRD, 3, "Green");
        alice.addCard(bird);

        GameState game = new GameState(List.of(alice));

        game.playCard(alice, 0);
        game.finishRound(Map.of());

        Deck deck = new Deck(new Random(42));

        assertThrows(IllegalStateException.class,
                () -> game.reshuffleDiscardInto(deck));

        assertEquals(60, deck.remaining());
        assertEquals(List.of(bird), game.getDiscardPile());
    }

    @Test
    void recycledCardCanBePlayedAgain() {
        Player alice = new Player("Alice");

        Card bird = new Card(Card.Type.BIRD, 4, "Yellow");
        alice.addCard(bird);

        GameState game = new GameState(List.of(alice));

        game.playCard(alice, 0);
        game.finishRound(Map.of());

        Deck deck = emptyDeck();

        assertEquals(1, game.reshuffleDiscardInto(deck));

        Card recycled = deck.draw();
        assertSame(bird, recycled);

        alice.addCard(recycled);
        game.verifyCardConservation();

        assertSame(bird, game.playCard(alice, 0));

        game.finishRound(Map.of());

        assertEquals(List.of(bird), game.getDiscardPile());
        game.verifyCardConservation();
    }
}
