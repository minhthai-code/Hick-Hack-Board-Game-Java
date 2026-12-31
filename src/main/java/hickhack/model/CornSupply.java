package hickhack.model;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Random;
import java.util.Set;

public final class CornSupply {

    private static final int INITIAL_COUNT = 26;

    private final EnumMap<CornCube.CornType, Integer> remaining =
            new EnumMap<>(CornCube.CornType.class);

    private final Random random;

    public CornSupply() {
        this(new Random());
    }

    public CornSupply(Random random) {
        this.random = Objects.requireNonNull(random);

        for (CornCube.CornType type : CornCube.CornType.values()) {
            remaining.put(type, INITIAL_COUNT);
        }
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
        List<CornCube.CornType> available = new ArrayList<>();

        for (CornCube.CornType type : CornCube.CornType.values()) {
            if (getRemaining(type) > 0) {
                available.add(type);
            }
        }

        if (available.isEmpty()) {
            throw new IllegalStateException("Corn supply is empty");
        }

        CornCube.CornType selected =
                available.get(random.nextInt(available.size()));

        return takeCorn(selected);
    }

    public void distributeInitialCorn(List<Farm> farms) {
        Objects.requireNonNull(farms, "Farms cannot be null");

        if (farms.size() != 6) {
            throw new IllegalArgumentException(
                    "Exactly six farms are required");
        }

        Set<String> colors = new HashSet<>();

        for (Farm farm : farms) {
            Objects.requireNonNull(farm, "Farm cannot be null");

            if (!colors.add(farm.getColor())) {
                throw new IllegalArgumentException("Duplicate farm color");
            }

            if (!farm.getCornCubes().isEmpty()) {
                throw new IllegalStateException(
                        "Initial corn already present");
            }
        }

        for (Farm farm : farms) {
            farm.addCorn(takeRandomCorn());
        }
    }

    public boolean isEmpty() {
        return getTotalRemaining() == 0;
    }
}
