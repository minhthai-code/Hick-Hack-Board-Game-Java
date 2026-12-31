package hickhack.model;

import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Random;
import java.util.Set;

public final class CornSupply {

    private static final int FARM_COUNT = 6;

    private final EnumMap<CornCube.CornType, Integer> remaining =
            new EnumMap<>(CornCube.CornType.class);

    private final Random random;

    public CornSupply() {
        this(new Random());
    }

    public CornSupply(Random random) {
        this.random = Objects.requireNonNull(
                random, "Random cannot be null");

        remaining.put(CornCube.CornType.GREEN, 37);
        remaining.put(CornCube.CornType.BLUE, 26);
        remaining.put(CornCube.CornType.YELLOW, 15);
    }

    public int getRemaining(CornCube.CornType type) {
        Objects.requireNonNull(type, "Corn type cannot be null");
        return remaining.get(type);
    }

    public int getTotalRemaining() {
        int total = 0;

        for (int count : remaining.values()) {
            total += count;
        }

        return total;
    }

    public boolean canSupplyAllFarms() {
        return getTotalRemaining() >= FARM_COUNT;
    }

    public CornCube takeCorn(CornCube.CornType type) {
        int count = getRemaining(type);

        if (count == 0) {
            throw new IllegalStateException(
                    "No remaining corn of type: " + type);
        }

        remaining.put(type, count - 1);

        return new CornCube(type);
    }

    public CornCube takeRandomCorn() {
        int total = getTotalRemaining();

        if (total == 0) {
            throw new IllegalStateException("Corn supply is empty");
        }

        int selectedIndex = random.nextInt(total);

        for (CornCube.CornType type : CornCube.CornType.values()) {

            int count = getRemaining(type);

            if (selectedIndex < count) {
                return takeCorn(type);
            }

            selectedIndex -= count;
        }

        throw new IllegalStateException(
                "Unable to select corn from supply");
    }

    public void distributeInitialCorn(List<Farm> farms) {
        validateFarms(farms);

        for (Farm farm : farms) {
            if (!farm.getCornCubes().isEmpty()) {
                throw new IllegalStateException(
                        "Initial corn already present");
            }
        }

        distributeOneCornToEachFarm(farms);
    }

    public void supplyFarms(List<Farm> farms) {
        validateFarms(farms);

        distributeOneCornToEachFarm(farms);
    }

    private void distributeOneCornToEachFarm(List<Farm> farms) {

        if (!canSupplyAllFarms()) {
            throw new IllegalStateException(
                    "Not enough corn to supply all farms");
        }

        for (Farm farm : farms) {
            farm.addCorn(takeRandomCorn());
        }
    }

    private void validateFarms(List<Farm> farms) {
        Objects.requireNonNull(farms, "Farms cannot be null");

        if (farms.size() != FARM_COUNT) {
            throw new IllegalArgumentException(
                    "Exactly six farms are required");
        }

        Set<String> colors = new HashSet<>();

        for (Farm farm : farms) {
            Objects.requireNonNull(farm, "Farm cannot be null");

            if (!colors.add(farm.getColor())) {
                throw new IllegalArgumentException(
                        "Duplicate farm color");
            }
        }
    }

    public boolean isEmpty() {
        return getTotalRemaining() == 0;
    }
}
