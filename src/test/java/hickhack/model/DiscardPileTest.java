package hickhack.model;

import static org.junit.jupiter.api.Assertions.*;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

class DiscardPileTest {

    @Test
    void playedBirdGoesToDiscardPile() {
        Player alice = new Player("Alice");
        Card bird = new Card(Card.Type.BIRD, 3, "Red");
        alice.addCard(bird);

        GameState game = new GameState(List.of(alice));

        assertSame(bird, game.playCard(alice, 0));
        assertTrue(alice.getHand().isEmpty());
        assertEquals(List.of(bird), game.getPlayedCards());

        game.finishRound(Map.of());

        assertTrue(game.getPlayedCards().isEmpty());
        assertEquals(List.of(bird), game.getDiscardPile());
        assertTrue(alice.getScorePile().isEmpty());

        game.verifyCardConservation();
    }

    @Test
    void capturedBirdGoesToFoxPlayersScorePile() {
        Player alice = new Player("Alice");
        Player bob = new Player("Bob");

        Card bird = new Card(Card.Type.BIRD, 5, "Red");
        Card fox = new Card(Card.Type.FOX, 4, "Red");

        alice.addCard(bird);
        bob.addCard(fox);

        GameState game = new GameState(List.of(alice, bob));

        game.playCard(alice, 0);
        game.playCard(bob, 0);

        game.finishRound(Map.of(bird, bob));

        assertTrue(game.getPlayedCards().isEmpty());
        assertEquals(List.of(fox), game.getDiscardPile());
        assertEquals(List.of(bird), bob.getScorePile());
        assertEquals(5, bob.calculateScore());

        game.verifyCardConservation();
    }

    @Test
    void capturedFleeingBirdContributesNegativePoints() {
        Player alice = new Player("Alice");
        Player bob = new Player("Bob");

        Card fleeingBird = new Card(
                Card.Type.FLEEING_BIRD, -2, "Blue");

        alice.addCard(fleeingBird);

        GameState game = new GameState(List.of(alice, bob));

        game.playCard(alice, 0);
        game.finishRound(Map.of(fleeingBird, bob));

        assertEquals(-2, bob.calculateScore());
        assertTrue(game.getDiscardPile().isEmpty());

        game.verifyCardConservation();
    }

    @Test
    void cannotCaptureCardThatWasNotPlayed() {
        Player alice = new Player("Alice");
        Player bob = new Player("Bob");

        Card bird = new Card(Card.Type.BIRD, 3, "Red");
        Card otherBird = new Card(Card.Type.BIRD, 4, "Blue");

        alice.addCard(bird);

        GameState game = new GameState(List.of(alice, bob));
        game.playCard(alice, 0);

        assertThrows(IllegalArgumentException.class,
                () -> game.finishRound(
                        Map.of(otherBird, bob)));

        assertEquals(List.of(bird), game.getPlayedCards());
        assertTrue(game.getDiscardPile().isEmpty());
        assertTrue(bob.getScorePile().isEmpty());
    }

    @Test
    void foxCannotBeCaptured() {
        Player alice = new Player("Alice");
        Player bob = new Player("Bob");

        Card fox = new Card(Card.Type.FOX, 5, "Green");
        alice.addCard(fox);

        GameState game = new GameState(List.of(alice, bob));
        game.playCard(alice, 0);

        assertThrows(IllegalArgumentException.class,
                () -> game.finishRound(Map.of(fox, bob)));

        assertEquals(List.of(fox), game.getPlayedCards());
        assertTrue(bob.getScorePile().isEmpty());
    }

    @Test
    void duplicateCardIsDetected() {
        Player alice = new Player("Alice");
        Card bird = new Card(Card.Type.BIRD, 3, "Yellow");

        alice.addCard(bird);

        GameState game = new GameState(List.of(alice));
        game.playCard(alice, 0);

        // Simulate a bug: the same card is put back in hand.
        alice.addCard(bird);

        assertThrows(IllegalStateException.class,
                game::verifyCardConservation);
    }

    @Test
    void missingCardIsDetected() throws Exception {
        Player alice = new Player("Alice");
        Card bird = new Card(Card.Type.BIRD, 4, "Orange");

        alice.addCard(bird);

        GameState game = new GameState(List.of(alice));
        game.playCard(alice, 0);

        // Simulate internal state corruption for testing.
        Field field = GameState.class
                .getDeclaredField("playedCards");

        field.setAccessible(true);
        List<?> pending = (List<?>) field.get(game);
        pending.clear();

        assertThrows(IllegalStateException.class,
                game::verifyCardConservation);
    }

    @Test
    void unknownPlayerCannotPlayCard() {
        Player alice = new Player("Alice");
        Player outsider = new Player("Outsider");

        Card bird = new Card(Card.Type.BIRD, 3, "Purple");
        outsider.addCard(bird);

        GameState game = new GameState(List.of(alice));

        assertThrows(IllegalArgumentException.class,
                () -> game.playCard(outsider, 0));

        assertEquals(List.of(bird), outsider.getHand());
        assertTrue(game.getPlayedCards().isEmpty());
    }
}
