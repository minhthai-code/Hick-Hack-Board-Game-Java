package hickhack.model;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.Map;
import java.util.Random;
import org.junit.jupiter.api.Test;

class GameIntegrationTest {

    private final RoundResolver resolver = new RoundResolver();

    @Test
    void singleBirdCollectsCornThenCardIsDiscarded() {
        Player alice = new Player("Alice");
        Card bird = new Card(Card.Type.BIRD, 3, "Red");
        alice.addCard(bird);

        Farm farm = new Farm("Red");
        farm.addCorn(new CornCube(CornCube.CornType.GREEN));
        farm.addCorn(new CornCube(CornCube.CornType.YELLOW));

        GameState game = new GameState(List.of(alice));

        Card played = game.playCard(alice, 0);

        var grouped = resolver.groupSelectedCards(
                Map.of(alice, played));

        var result = resolver.resolveBirds(
                grouped.get(RoundResolver.FarmId.RED),
                farm,
                scriptedDie()
        );

        game.finishRound(Map.of());

        assertSame(alice, result.winner());
        assertEquals(2, result.cornCollected());
        assertTrue(result.rolls().isEmpty());

        assertEquals(4, alice.calculateScore());
        assertEquals(List.of(bird), game.getDiscardPile());
        assertTrue(game.getPlayedCards().isEmpty());
        assertTrue(farm.getCornCubes().isEmpty());

        game.verifyCardConservation();
    }

    @Test
    void birdCompetitionAwardsCornAndDiscardsBothCards() {
        Player alice = new Player("Alice");
        Player bob = new Player("Bob");

        Card aliceBird = new Card(Card.Type.BIRD, 3, "Blue");
        Card bobBird = new Card(Card.Type.BIRD, 5, "Blue");

        alice.addCard(aliceBird);
        bob.addCard(bobBird);

        Farm farm = new Farm("Blue");
        farm.addCorn(new CornCube(CornCube.CornType.GREEN));
        farm.addCorn(new CornCube(CornCube.CornType.BLUE));

        GameState game = new GameState(List.of(alice, bob));

        Card first = game.playCard(alice, 0);
        Card second = game.playCard(bob, 0);

        var grouped = resolver.groupSelectedCards(
                Map.of(alice, first, bob, second));

        // Alice: 3 + 6 = 9
        // Bob:   5 + 1 = 6
        var result = resolver.resolveBirds(
                grouped.get(RoundResolver.FarmId.BLUE),
                farm,
                scriptedDie(6, 1)
        );

        game.finishRound(Map.of());

        assertSame(alice, result.winner());
        assertEquals(2, result.rolls().size());

        assertEquals(3, alice.calculateScore());
        assertEquals(0, bob.calculateScore());

        assertEquals(
                List.of(aliceBird, bobBird),
                game.getDiscardPile()
        );

        assertTrue(farm.getCornCubes().isEmpty());

        game.verifyCardConservation();
    }

    @Test
    void negotiatedCornSharingThenBothBirdsAreDiscarded() {
        Player alice = new Player("Alice");
        Player bob = new Player("Bob");

        Card aliceBird = new Card(Card.Type.BIRD, 3, "Green");
        Card bobBird = new Card(Card.Type.BIRD, 4, "Green");

        alice.addCard(aliceBird);
        bob.addCard(bobBird);

        Farm farm = new Farm("Green");

        CornCube green = new CornCube(CornCube.CornType.GREEN);
        CornCube yellow = new CornCube(CornCube.CornType.YELLOW);

        farm.addCorn(green);
        farm.addCorn(yellow);

        GameState game = new GameState(List.of(alice, bob));

        Card first = game.playCard(alice, 0);
        Card second = game.playCard(bob, 0);

        var grouped = resolver.groupSelectedCards(
                Map.of(alice, first, bob, second));

        var shares = resolver.resolveBirdsByAgreement(
                grouped.get(RoundResolver.FarmId.GREEN),
                farm,
                Map.of(
                        alice, List.of(green),
                        bob, List.of(yellow)
                )
        );

        game.finishRound(Map.of());

        assertEquals(List.of(green), shares.get(alice));
        assertEquals(List.of(yellow), shares.get(bob));

        assertEquals(1, alice.calculateScore());
        assertEquals(3, bob.calculateScore());

        assertEquals(2, game.getDiscardPile().size());
        assertTrue(game.getDiscardPile().contains(aliceBird));
        assertTrue(game.getDiscardPile().contains(bobBird));
        assertTrue(farm.getCornCubes().isEmpty());

        game.verifyCardConservation();
    }

    private Die scriptedDie(int... values) {
        Random random = new Random() {
            private int index = 0;

            @Override
            public int nextInt(int bound) {
                if (bound != 6 || index >= values.length) {
                    throw new AssertionError(
                            "Unexpected dice roll");
                }

                int value = values[index++];

                if (value < 1 || value > 6) {
                    throw new IllegalArgumentException(
                            "Invalid dice value");
                }

                return value - 1;
            }
        };

        return new Die(random);
    }
}
