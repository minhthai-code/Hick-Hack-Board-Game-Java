package hickhack.model;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import org.junit.jupiter.api.Test;

class DeckTest {

    @Test
    void deckContains60Cards() {
        Deck deck = new Deck(new Random(42));

        assertEquals(60, deck.remaining());
        assertFalse(deck.isEmpty());
    }

    @Test
    void eachColorHasCorrectCardComposition() {
        Deck deck = new Deck(new Random(42));
        Map<String, Integer> counts = new HashMap<>();

        while (!deck.isEmpty()) {
            Card card = deck.draw();
            String key = card.getColor() + ":"
                    + card.getType() + ":" + card.getValue();
            counts.merge(key, 1, Integer::sum);
        }

        String[] colors = {
            "Red", "Blue", "Green",
            "Yellow", "Purple", "Orange"
        };

        for (String color : colors) {
            assertEquals(2, counts.getOrDefault(
                color + ":BIRD:3", 0));
            assertEquals(2, counts.getOrDefault(
                color + ":BIRD:4", 0));
            assertEquals(1, counts.getOrDefault(
                color + ":BIRD:5", 0));
            assertEquals(1, counts.getOrDefault(
                color + ":BIRD:6", 0));

            for (int value = 4; value <= 6; value++) {
                assertEquals(1, counts.getOrDefault(
                    color + ":FOX:" + value, 0));
            }

            assertEquals(1, counts.getOrDefault(
                color + ":FLEEING_BIRD:-2", 0));
        }

        assertEquals(60, counts.values()
            .stream().mapToInt(Integer::intValue).sum());
    }

    @Test
    void drawingCardReducesDeckSize() {
        Deck deck = new Deck(new Random(42));

        Card card = deck.draw();

        assertNotNull(card);
        assertEquals(59, deck.remaining());
    }

    @Test
    void drawingFromEmptyDeckThrowsException() {
        Deck deck = new Deck(new Random(42));

        for (int i = 0; i < 60; i++) {
            deck.draw();
        }

        assertTrue(deck.isEmpty());
        assertEquals(0, deck.remaining());

        assertThrows(IllegalStateException.class, deck::draw);
    }

    @Test
    void sameRandomSeedProducesSameOrder() {
        Deck first = new Deck(new Random(42));
        Deck second = new Deck(new Random(42));

        List<String> firstOrder = new ArrayList<>();
        List<String> secondOrder = new ArrayList<>();

        while (!first.isEmpty()) {
            firstOrder.add(first.draw().toString());
            secondOrder.add(second.draw().toString());
        }

        assertEquals(firstOrder, secondOrder);
    }

    @Test
    void reshufflingDoesNotChangeCardComposition() {
        Deck deck = new Deck(new Random(42));

        List<String> before = new ArrayList<>();
        Deck reference = new Deck(new Random(42));

        while (!reference.isEmpty()) {
            before.add(reference.draw().toString());
        }

        deck.shuffle();

        List<String> after = new ArrayList<>();
        while (!deck.isEmpty()) {
            after.add(deck.draw().toString());
        }

        before.sort(String::compareTo);
        after.sort(String::compareTo);

        assertEquals(before, after);
    }
}
