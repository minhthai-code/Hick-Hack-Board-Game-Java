package hickhack.model;

import java.util.Objects;
import java.util.Random;

public final class Die {
    private final Random random;

    public Die() {
        this(new Random());
    }

    public Die(Random random) {
        this.random = Objects.requireNonNull(random, "Random cannot be null");
    }

    public int roll() {
        return random.nextInt(6) + 1;
    }
}
