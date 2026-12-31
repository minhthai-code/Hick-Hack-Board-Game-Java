package hickhack.model;

import java.util.Objects;

public final class CornCube {
    public enum CornType {
        GREEN, BLUE, YELLOW
    }

    private final CornType type;

    public CornCube(CornType type) {
        this.type = Objects.requireNonNull(type, "Corn type cannot be null");
    }

    public CornType getType() {
        return type;
    }

    public int getPoints() {
        return switch (type) {
            case GREEN -> 1;
            case BLUE -> 2;
            case YELLOW -> 3;
        };
    }

    @Override
    public String toString() {
        return type.name();
    }
}
