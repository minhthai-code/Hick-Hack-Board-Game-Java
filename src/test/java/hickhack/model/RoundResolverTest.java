package hickhack.model;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

class RoundResolverTest {

    private final RoundResolver resolver = new RoundResolver();

    @Test
    void groupsAllFarmColorsAndCardCategories() {

        Map<Player, Card> selected = new LinkedHashMap<>();

        selected.put(new Player("Alice"),
                new Card(Card.Type.BIRD, 5, "Red"));

        selected.put(new Player("Bob"),
                new Card(Card.Type.FOX, 4, "Red"));

        selected.put(new Player("Charlie"),
                new Card(Card.Type.FLEEING_BIRD, -2, "Blue"));

        selected.put(new Player("David"),
                new Card(Card.Type.BIRD, 3, "Green"));

        selected.put(new Player("Emma"),
                new Card(Card.Type.FOX, 5, "Yellow"));

        selected.put(new Player("Frank"),
                new Card(Card.Type.FLEEING_BIRD, -2, "Purple"));

        selected.put(new Player("Grace"),
                new Card(Card.Type.BIRD, 6, "Orange"));

        var result = resolver.groupSelectedCards(selected);

        assertEquals(
                List.of(
                        RoundResolver.FarmId.RED,
                        RoundResolver.FarmId.BLUE,
                        RoundResolver.FarmId.GREEN,
                        RoundResolver.FarmId.YELLOW,
                        RoundResolver.FarmId.PURPLE,
                        RoundResolver.FarmId.ORANGE
                ),
                new ArrayList<>(result.keySet())
        );

        assertEquals(1, result.get(RoundResolver.FarmId.RED)
                .birds().size());

        assertEquals(1, result.get(RoundResolver.FarmId.RED)
                .foxes().size());

        assertEquals(1, result.get(RoundResolver.FarmId.BLUE)
                .fleeingBirds().size());

        assertEquals(1, result.get(RoundResolver.FarmId.GREEN)
                .birds().size());

        assertEquals(1, result.get(RoundResolver.FarmId.YELLOW)
                .foxes().size());

        assertEquals(1, result.get(RoundResolver.FarmId.PURPLE)
                .fleeingBirds().size());

        assertEquals(1, result.get(RoundResolver.FarmId.ORANGE)
                .birds().size());
    }

    @Test
    void playerOrderIsDeterministic() {

        Player zoe = new Player("Zoe");
        Player alice = new Player("Alice");

        Card zoeCard = new Card(Card.Type.BIRD, 3, "Red");
        Card aliceCard = new Card(Card.Type.BIRD, 4, "Red");

        Map<Player, Card> first = new LinkedHashMap<>();
        first.put(zoe, zoeCard);
        first.put(alice, aliceCard);

        Map<Player, Card> second = new LinkedHashMap<>();
        second.put(alice, aliceCard);
        second.put(zoe, zoeCard);

        var firstResult = resolver.groupSelectedCards(first);
        var secondResult = resolver.groupSelectedCards(second);

        assertEquals(
                List.of("Alice", "Zoe"),
                playerNames(firstResult.get(RoundResolver.FarmId.RED).birds())
        );

        assertEquals(
                playerNames(firstResult.get(RoundResolver.FarmId.RED).birds()),
                playerNames(secondResult.get(RoundResolver.FarmId.RED).birds())
        );
    }

    @Test
    void rejectsNullInputAndNullEntries() {

        assertThrows(
                NullPointerException.class,
                () -> resolver.groupSelectedCards(null)
        );

        Map<Player, Card> nullPlayer = new HashMap<>();
        nullPlayer.put(null, new Card(Card.Type.BIRD, 3, "Red"));

        assertThrows(
                NullPointerException.class,
                () -> resolver.groupSelectedCards(nullPlayer)
        );

        Map<Player, Card> nullCard = new HashMap<>();
        nullCard.put(new Player("Alice"), null);

        assertThrows(
                NullPointerException.class,
                () -> resolver.groupSelectedCards(nullCard)
        );
    }

    @Test
    void returnedCollectionsAreImmutable() {

        var result = resolver.groupSelectedCards(
                Map.of(
                        new Player("Alice"),
                        new Card(Card.Type.BIRD, 3, "Red")
                )
        );

        assertThrows(
                UnsupportedOperationException.class,
                () -> result.put(
                        RoundResolver.FarmId.BLUE,
                        result.get(RoundResolver.FarmId.RED)
                )
        );

        assertThrows(
                UnsupportedOperationException.class,
                () -> result.get(RoundResolver.FarmId.RED)
                        .birds().clear()
        );
    }

    @Test
    void emptySelectionReturnsEmptyMap() {

        var result = resolver.groupSelectedCards(Map.of());

        assertTrue(result.isEmpty());
    }

    private List<String> playerNames(
            List<Map.Entry<Player, Card>> entries) {

        return entries.stream()
                .map(entry -> entry.getKey().getName())
                .toList();
    }
}
