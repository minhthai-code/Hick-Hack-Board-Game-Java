package hickhack.model;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.Map;
import java.util.Random;
import org.junit.jupiter.api.Test;

class BirdResolutionTest {

    private final RoundResolver resolver = new RoundResolver();

    @Test
    void singleBirdTakesAllCornWithoutRolling() {
        Player alice = new Player("Alice");
        Farm farm = new Farm("Red");

        farm.addCorn(new CornCube(CornCube.CornType.GREEN));
        farm.addCorn(new CornCube(CornCube.CornType.BLUE));

        var grouped = resolver.groupSelectedCards(Map.of(
            alice, new Card(Card.Type.BIRD, 3, "Red")
        ));

        var result = resolver.resolveBirds(
            grouped.get(RoundResolver.FarmId.RED),
            farm,
            scriptedDie()
        );

        assertSame(alice, result.winner());
        assertEquals(2, result.cornCollected());
        assertEquals(3, alice.calculateScore());
        assertTrue(farm.getCornCubes().isEmpty());
        assertTrue(result.rolls().isEmpty());
    }

    @Test
    void highestCardPlusDiceWins() {
        Player alice = new Player("Alice");
        Player bob = new Player("Bob");
        Farm farm = new Farm("Red");

        farm.addCorn(new CornCube(CornCube.CornType.YELLOW));

        var grouped = resolver.groupSelectedCards(Map.of(
            alice, new Card(Card.Type.BIRD, 3, "Red"),
            bob, new Card(Card.Type.BIRD, 6, "Red")
        ));

        // Alice: 3 + 6 = 9
        // Bob:   6 + 2 = 8
        var result = resolver.resolveBirds(
            grouped.get(RoundResolver.FarmId.RED),
            farm,
            scriptedDie(6, 2)
        );

        assertSame(alice, result.winner());
        assertEquals(3, alice.calculateScore());
        assertEquals(0, bob.calculateScore());
        assertEquals(2, result.rolls().size());
        assertTrue(farm.getCornCubes().isEmpty());
    }

    @Test
    void tiedLeadersRollAgain() {
        Player alice = new Player("Alice");
        Player bob = new Player("Bob");
        Player cara = new Player("Cara");
        Farm farm = new Farm("Blue");

        farm.addCorn(new CornCube(CornCube.CornType.GREEN));

        var grouped = resolver.groupSelectedCards(Map.of(
            alice, new Card(Card.Type.BIRD, 3, "Blue"),
            bob, new Card(Card.Type.BIRD, 5, "Blue"),
            cara, new Card(Card.Type.BIRD, 4, "Blue")
        ));

        // Round 1: Alice 9, Bob 9, Cara 5
        // Round 2: Alice 4, Bob 7
        var result = resolver.resolveBirds(
            grouped.get(RoundResolver.FarmId.BLUE),
            farm,
            scriptedDie(6, 4, 1, 1, 2)
        );

        assertSame(bob, result.winner());
        assertEquals(5, result.rolls().size());
        assertEquals(1, bob.calculateScore());
        assertEquals(0, alice.calculateScore());
        assertEquals(0, cara.calculateScore());
    }

    @Test
    void foxMustBeResolvedSeparately() {
        Player alice = new Player("Alice");
        Player bob = new Player("Bob");
        Farm farm = new Farm("Red");

        var grouped = resolver.groupSelectedCards(Map.of(
            alice, new Card(Card.Type.BIRD, 3, "Red"),
            bob, new Card(Card.Type.FOX, 4, "Red")
        ));

        assertThrows(IllegalArgumentException.class,
            () -> resolver.resolveBirds(
                grouped.get(RoundResolver.FarmId.RED),
                farm,
                scriptedDie()
            ));
    }


    @Test
    void agreedSharingDistributesCornWithoutDice() {
        Player alice = new Player("Alice");
        Player bob = new Player("Bob");
        Farm farm = new Farm("Red");

        CornCube green = new CornCube(CornCube.CornType.GREEN);
        CornCube yellow = new CornCube(CornCube.CornType.YELLOW);

        farm.addCorn(green);
        farm.addCorn(yellow);

        var grouped = resolver.groupSelectedCards(Map.of(
                alice, new Card(Card.Type.BIRD, 3, "Red"),
                bob, new Card(Card.Type.BIRD, 5, "Red")
        ));

        var shares = resolver.resolveBirdsByAgreement(
                grouped.get(RoundResolver.FarmId.RED),
                farm,
                Map.of(
                        alice, List.of(green),
                        bob, List.of(yellow)
                )
        );

        assertEquals(1, alice.calculateScore());
        assertEquals(3, bob.calculateScore());
        assertTrue(farm.getCornCubes().isEmpty());

        assertEquals(List.of(green), shares.get(alice));
        assertEquals(List.of(yellow), shares.get(bob));

        assertThrows(UnsupportedOperationException.class,
                () -> shares.get(alice).clear());
    }

    @Test
    void invalidAgreementDoesNotRemoveCorn() {
        Player alice = new Player("Alice");
        Player bob = new Player("Bob");
        Farm farm = new Farm("Blue");

        CornCube green = new CornCube(CornCube.CornType.GREEN);
        CornCube blue = new CornCube(CornCube.CornType.BLUE);

        farm.addCorn(green);
        farm.addCorn(blue);

        var grouped = resolver.groupSelectedCards(Map.of(
                alice, new Card(Card.Type.BIRD, 3, "Blue"),
                bob, new Card(Card.Type.BIRD, 4, "Blue")
        ));

        // Invalid: both players try to take the same cube.
        assertThrows(IllegalArgumentException.class,
                () -> resolver.resolveBirdsByAgreement(
                        grouped.get(RoundResolver.FarmId.BLUE),
                        farm,
                        Map.of(
                                alice, List.of(green),
                                bob, List.of(green)
                        )
                )
        );

        assertEquals(2, farm.getCornCubes().size());
        assertEquals(0, alice.calculateScore());
        assertEquals(0, bob.calculateScore());
    }


    private Die scriptedDie(int... values) {
        Random random = new Random() {
            private int index = 0;

            @Override
            public int nextInt(int bound) {
                if (bound != 6 || index >= values.length) {
                    throw new AssertionError("Unexpected dice roll");
                }
                int value = values[index++];
                if (value < 1 || value > 6) {
                    throw new IllegalArgumentException("Invalid roll");
                }
                return value - 1;
            }
        };

        return new Die(random);
    }
}
