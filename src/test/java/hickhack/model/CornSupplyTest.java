package hickhack.model;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.Test;

class CornSupplyTest {

    @Test
    void initialSupplyContains78Cubes() {
        CornSupply supply = new CornSupply();

        assertEquals(78, supply.getTotalRemaining());
        assertEquals(26,
            supply.getRemaining(CornCube.CornType.GREEN));
        assertEquals(26,
            supply.getRemaining(CornCube.CornType.BLUE));
        assertEquals(26,
            supply.getRemaining(CornCube.CornType.YELLOW));
    }

    @Test
    void takingCornReducesSupplyExactlyOnce() {
        CornSupply supply = new CornSupply();

        CornCube cube =
            supply.takeCorn(CornCube.CornType.GREEN);

        assertEquals(1, cube.getPoints());
        assertEquals(25,
            supply.getRemaining(CornCube.CornType.GREEN));
        assertEquals(77, supply.getTotalRemaining());
    }

    @Test
    void supplyCannotBecomeNegative() {
        CornSupply supply = new CornSupply();

        for (int i = 0; i < 26; i++) {
            supply.takeCorn(CornCube.CornType.BLUE);
        }

        assertThrows(IllegalStateException.class,
            () -> supply.takeCorn(CornCube.CornType.BLUE));

        assertEquals(0,
            supply.getRemaining(CornCube.CornType.BLUE));
    }

    @Test
    void initialDistributionPreservesTotalCorn() {
        CornSupply supply = new CornSupply(new Random(42));

        List<Farm> farms = List.of(
            new Farm("Red"),
            new Farm("Blue"),
            new Farm("Green"),
            new Farm("Yellow"),
            new Farm("Purple"),
            new Farm("Orange")
        );

        supply.distributeInitialCorn(farms);

        int farmCorn = farms.stream()
            .mapToInt(f -> f.getCornCubes().size())
            .sum();

        assertEquals(6, farmCorn);
        assertEquals(72, supply.getTotalRemaining());
        assertEquals(78, farmCorn + supply.getTotalRemaining());
    }

    @Test
    void duplicateFarmColorsAreRejected() {
        CornSupply supply = new CornSupply();

        List<Farm> farms = List.of(
            new Farm("Red"),
            new Farm("Red"),
            new Farm("Green"),
            new Farm("Yellow"),
            new Farm("Purple"),
            new Farm("Orange")
        );

        assertThrows(IllegalArgumentException.class,
            () -> supply.distributeInitialCorn(farms));

        assertEquals(78, supply.getTotalRemaining());
    }
}
