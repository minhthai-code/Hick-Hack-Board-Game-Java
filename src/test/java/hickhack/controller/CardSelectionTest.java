package hickhack.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import hickhack.model.Card;
import java.util.List;
import org.junit.jupiter.api.Test;

class CardSelectionTest {

    private final Card redBird = new Card(Card.Type.BIRD, 3, "Red");
    private final Card sameRedBird = new Card(Card.Type.BIRD, 3, "Red");
    private final Card redFox = new Card(Card.Type.FOX, 4, "Red");
    private final Card blueFox = new Card(Card.Type.FOX, 5, "Blue");
    private final List<Card> hand = List.of(redBird, sameRedBird, redFox, blueFox);

    @Test
    void completesWithTheRequiredNumberOfCards() {
        CardSelection selection = new CardSelection(hand, 2);
        assertTrue(selection.toggle(redBird).isEmpty());
        assertFalse(selection.isComplete());
        assertTrue(selection.toggle(blueFox).isEmpty());
        assertTrue(selection.isComplete());
        assertEquals(List.of(redBird, blueFox), selection.cards());
    }

    @Test
    void rejectsMoreCardsThanAllowed() {
        CardSelection selection = new CardSelection(hand, 1);
        selection.toggle(redBird);
        assertTrue(selection.toggle(blueFox).isPresent());
        assertEquals(List.of(redBird), selection.cards());
    }

    @Test
    void rejectsBirdAndFoxOfTheSameColorInEitherOrder() {
        CardSelection birdFirst = new CardSelection(hand, 2);
        birdFirst.toggle(redBird);
        assertTrue(birdFirst.toggle(redFox).isPresent());

        CardSelection foxFirst = new CardSelection(hand, 2);
        foxFirst.toggle(redFox);
        assertTrue(foxFirst.toggle(redBird).isPresent());
        assertEquals(List.of(redFox), foxFirst.cards());
    }

    @Test
    void togglingASelectedCardRemovesIt() {
        CardSelection selection = new CardSelection(hand, 2);
        selection.toggle(redBird);
        selection.toggle(redBird);
        assertTrue(selection.cards().isEmpty());
    }

    @Test
    void keepsIdenticalCardsApart() {
        CardSelection selection = new CardSelection(hand, 2);
        selection.toggle(redBird);
        assertFalse(selection.contains(sameRedBird));
        assertTrue(selection.toggle(sameRedBird).isEmpty());
        assertTrue(selection.isComplete());
    }

    @Test
    void rejectsCardsFromAnotherHand() {
        CardSelection selection = new CardSelection(hand, 1);
        Card foreign = new Card(Card.Type.BIRD, 6, "Green");
        assertThrows(IllegalArgumentException.class, () -> selection.toggle(foreign));
    }
}
