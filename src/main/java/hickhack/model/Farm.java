package hickhack.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public final class Farm {
    private final String color;
    private final List<CornCube> cornCubes = new ArrayList<>();

    public Farm(String color) {
        this.color = Card.normalizeColor(color);
    }

    public String getColor() {
        return color;
    }

    public List<CornCube> getCornCubes() {
        return Collections.unmodifiableList(cornCubes);
    }

    public void addCorn(CornCube cube) {
        cornCubes.add(Objects.requireNonNull(cube, "Corn cannot be null"));
    }

    public CornCube takeGreenCorn() {
        for (int i = 0; i < cornCubes.size(); i++) {
            if (cornCubes.get(i).getType() == CornCube.CornType.GREEN) {
                return cornCubes.remove(i);
            }
        }
        return null;
    }

    public List<CornCube> takeAllCorn() {
        List<CornCube> collected = new ArrayList<>(cornCubes);
        cornCubes.clear();
        return collected;
    }

    public void clearCorn() {
        cornCubes.clear();
    }

    @Override
    public String toString() {
        return "Farm (" + color + ") with corn: " + cornCubes;
    }
}
