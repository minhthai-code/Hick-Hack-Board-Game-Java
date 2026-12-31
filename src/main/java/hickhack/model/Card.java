package hickhack.model;

import java.util.Locale;
import java.util.Objects;
import java.util.Set;

public final class Card {
    public enum Type {
        BIRD, FOX, FLEEING_BIRD
    }

    private static final Set<String> COLORS =
            Set.of("red", "blue", "green", "yellow", "purple", "orange");

    private final Type type;
    private final int value;
    private final String color;

    public Card(Type type, int value, String color) {
        this.type = Objects.requireNonNull(type, "Card type cannot be null");
        this.color = normalizeColor(color);

        boolean valid = switch (type) {
            case BIRD -> value >= 3 && value <= 6;
            case FOX -> value >= 4 && value <= 6;
            case FLEEING_BIRD -> value == -2;
        };

        if (!valid) {
            throw new IllegalArgumentException("Invalid card value: " + value);
        }

        this.value = value;
    }

    public static String normalizeColor(String color) {
        Objects.requireNonNull(color, "Color cannot be null");

        String normalized = color.trim().toLowerCase(Locale.ROOT);
        if (!COLORS.contains(normalized)) {
            throw new IllegalArgumentException("Invalid farm color: " + color);
        }

        return normalized.substring(0, 1).toUpperCase(Locale.ROOT)
                + normalized.substring(1);
    }

    public Type getType() {
        return type;
    }

    public int getValue() {
        return value;
    }

    public String getColor() {
        return color;
    }

    public boolean isBird() {
        return type == Type.BIRD;
    }

    @Override
    public String toString() {
        String displayColor = color.equals("Orange") ? "Black" : color;
        return type + "(" + value + ", " + displayColor + ")";
    }
}
