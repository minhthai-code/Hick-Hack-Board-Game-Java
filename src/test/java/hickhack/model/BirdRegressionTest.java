package hickhack.model;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.Map;
import java.util.Random;
import org.junit.jupiter.api.Test;

class BirdRegressionTest {

    private final RoundResolver resolver = new RoundResolver();

    @Test
    void repeatedTiesOnlyRerollEligiblePlayers() {
        Player alice = new Player("Alice");
        Player bob = new Player("Bob");
        Player cara = new Player("Cara");

        Farm farm = new Farm("Red");
        farm.addCorn(new CornCube(CornCube.CornType.GREEN));

        var grouped = resolver.groupSelectedCards(Map.of(
                alice, new Card(Card.Type.BIRD, 3, "Red"),
                bob, new Card(Card.Type.BIRD, 5, "Red"),
                cara, new Card(Card.Type.BIRD, 4, "Red")
        ));

        // Round 1: Alice 9, Bob 9, Cara 5
        // Round 2: Alice 6, Bob 6
        // Round 3: Alice 4, Bob 7
        var result = resolver.resolveBirds(
                grouped.get(RoundResolver.FarmId.RED),
                farm,
                scriptedDie(6, 4, 1, 3, 1, 1, 2)
        );

        assertSame(bob, result.winner());
        assertEquals(7, result.rolls().size());

        assertEquals(
                List.of(alice, bob, cara, alice, bob, alice, bob),
                result.rolls().stream()
                        .map(RoundResolver.BirdRoll::player)
                        .toList()
        );

        assertEquals(1, bob.calculateScore());
        assertEquals(0, alice.calculateScore());
        assertEquals(0, cara.calculateScore());
        assertTrue(farm.getCornCubes().isEmpty());
    }

    @Test
    void birdCannotResolveAtWrongFarm() {
        Player alice = new Player("Alice");
        Farm farm = new Farm("Red");

        farm.addCorn(new CornCube(CornCube.CornType.YELLOW));

        var grouped = resolver.groupSelectedCards(Map.of(
                alice, new Card(Card.Type.BIRD, 3, "Blue")
        ));

        assertThrows(IllegalArgumentException.class,
                () -> resolver.resolveBirds(
                        grouped.get(RoundResolver.FarmId.BLUE),
                        farm,
                        scriptedDie()
                )
        );

        assertEquals(1, farm.getCornCubes().size());
        assertEquals(0, alice.calculateScore());
    }

    @Test
    void agreementCannotUseCornFromOutsideFarm() {
        Player alice = new Player("Alice");
        Player bob = new Player("Bob");
        Farm farm = new Farm("Green");

        CornCube first = new CornCube(CornCube.CornType.GREEN);
        CornCube second = new CornCube(CornCube.CornType.GREEN);
        CornCube fake = new CornCube(CornCube.CornType.GREEN);

        farm.addCorn(first);
        farm.addCorn(second);

        var grouped = resolver.groupSelectedCards(Map.of(
                alice, new Card(Card.Type.BIRD, 3, "Green"),
                bob, new Card(Card.Type.BIRD, 4, "Green")
        ));

        // Fake has the same color and value,
        // but is not an actual cube on this farm.
        assertThrows(IllegalArgumentException.class,
                () -> resolver.resolveBirdsByAgreement(
                        grouped.get(RoundResolver.FarmId.GREEN),
                        farm,
                        Map.of(
                                alice, List.of(first),
                                bob, List.of(fake)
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
