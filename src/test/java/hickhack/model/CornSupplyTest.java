package hickhack.model;

import static org.junit.jupiter.api.Assertions.*;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import org.junit.jupiter.api.Test;

class CornSupplyTest {

    private List<Farm> createFarms() {
        return List.of(
            new Farm("Red"),
            new Farm("Blue"),
            new Farm("Green"),
            new Farm("Yellow"),
            new Farm("Purple"),
            new Farm("Orange")
        );
    }

    @Test
    void initialSupplyContainsCorrectCornDistribution() {
        CornSupply supply = new CornSupply();

        assertEquals(78, supply.getTotalRemaining());
        assertEquals(37, supply.getRemaining(CornCube.CornType.GREEN));
        assertEquals(26, supply.getRemaining(CornCube.CornType.BLUE));
        assertEquals(15, supply.getRemaining(CornCube.CornType.YELLOW));
    }

    @Test
    void takingCornReducesSupplyExactlyOnce() {
        CornSupply supply = new CornSupply();

        CornCube cube = supply.takeCorn(CornCube.CornType.GREEN);

        assertEquals(CornCube.CornType.GREEN, cube.getType());
        assertEquals(1, cube.getPoints());
        assertEquals(36, supply.getRemaining(CornCube.CornType.GREEN));
        assertEquals(77, supply.getTotalRemaining());
    }

    @Test
    void randomCornDistributionPreservesAll78Cubes() {
        CornSupply supply = new CornSupply(new Random(42));

        Map<CornCube.CornType, Integer> drawn = new EnumMap<>(
            CornCube.CornType.class
        );

        while (!supply.isEmpty()) {
            CornCube cube = supply.takeRandomCorn();

            drawn.merge(cube.getType(), 1, Integer::sum);
        }

        assertEquals(37, drawn.get(CornCube.CornType.GREEN));
        assertEquals(26, drawn.get(CornCube.CornType.BLUE));
        assertEquals(15, drawn.get(CornCube.CornType.YELLOW));

        assertEquals(0, supply.getTotalRemaining());
        assertTrue(supply.isEmpty());
    }

    @Test
    void takingCornFromEmptySupplyIsRejected() {
        CornSupply supply = new CornSupply();

        for (int i = 0; i < 37; i++) {
            supply.takeCorn(CornCube.CornType.GREEN);
        }

        assertThrows(
            IllegalStateException.class,
            () -> supply.takeCorn(CornCube.CornType.GREEN)
        );
    }

    @Test
    void initialDistributionGivesOneCornToEachFarm() {
        CornSupply supply = new CornSupply(new Random(42));
        List<Farm> farms = createFarms();

        supply.distributeInitialCorn(farms);

        for (Farm farm : farms) {
            assertEquals(1, farm.getCornCubes().size());
        }

        assertEquals(72, supply.getTotalRemaining());
    }

    @Test
    void nextRoundAddsCornWithoutRemovingExistingCorn() {
        CornSupply supply = new CornSupply(new Random(42));
        List<Farm> farms = createFarms();

        supply.distributeInitialCorn(farms);
        supply.supplyFarms(farms);

        for (Farm farm : farms) {
            assertEquals(2, farm.getCornCubes().size());
        }

        assertEquals(66, supply.getTotalRemaining());
    }

    @Test
    void insufficientSupplyDoesNotPartiallyDistributeCorn() {
        CornSupply supply = new CornSupply();
        List<Farm> farms = createFarms();

        for (int i = 0; i < 37; i++) {
            supply.takeCorn(CornCube.CornType.GREEN);
        }

        for (int i = 0; i < 26; i++) {
            supply.takeCorn(CornCube.CornType.BLUE);
        }

        for (int i = 0; i < 10; i++) {
            supply.takeCorn(CornCube.CornType.YELLOW);
        }

        assertEquals(5, supply.getTotalRemaining());

        assertThrows(
            IllegalStateException.class,
            () -> supply.supplyFarms(farms)
        );

        assertEquals(5, supply.getTotalRemaining());

        for (Farm farm : farms) {
            assertTrue(farm.getCornCubes().isEmpty());
        }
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

        assertThrows(
            IllegalArgumentException.class,
            () -> supply.distributeInitialCorn(farms)
        );

        assertEquals(78, supply.getTotalRemaining());
    }
}
