package hickhack.model;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Random;
import org.junit.jupiter.api.Test;

class ModelTest {

    @Test
    void cardStoresCorrectValues() {
        Card card = new Card(Card.Type.BIRD, 5, "Red");

        assertEquals(Card.Type.BIRD, card.getType());
        assertEquals(5, card.getValue());
        assertEquals("Red", card.getColor());
        assertTrue(card.isBird());
    }

    @Test
    void invalidCardValuesAreRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> new Card(Card.Type.FOX, -2, "Blue"));
    }

    @Test
    void cornCubePointsAreCorrect() {
        assertEquals(1, new CornCube(CornCube.CornType.GREEN).getPoints());
        assertEquals(2, new CornCube(CornCube.CornType.BLUE).getPoints());
        assertEquals(3, new CornCube(CornCube.CornType.YELLOW).getPoints());
    }

    @Test
    void dieAlwaysRollsFromOneToSix() {
        Die die = new Die(new Random(123));

        for (int i = 0; i < 1000; i++) {
            int result = die.roll();
            assertTrue(result >= 1 && result <= 6);
        }
    }

    @Test
    void farmCanCollectGreenCorn() {
        Farm farm = new Farm("Green");
        farm.addCorn(new CornCube(CornCube.CornType.GREEN));
        farm.addCorn(new CornCube(CornCube.CornType.BLUE));

        CornCube collected = farm.takeGreenCorn();

        assertNotNull(collected);
        assertEquals(1, collected.getPoints());
        assertEquals(1, farm.getCornCubes().size());
    }

    @Test
    void playerScoreIncludesCapturedCardsAndCorn() {
        Player player = new Player("Player 1");

        player.addToScore(new Card(Card.Type.BIRD, 5, "Red"));
        player.addToScore(new Card(Card.Type.FLEEING_BIRD, -2, "Blue"));
        player.addToScore(new CornCube(CornCube.CornType.YELLOW));

        assertEquals(6, player.calculateScore());
    }
}
