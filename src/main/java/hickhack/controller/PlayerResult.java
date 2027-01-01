package hickhack.controller;

import java.util.Objects;

/**
 * The final result of one player, as shown on the winner screen.
 *
 * @param name the player's name
 * @param score the player's final score
 */
public record PlayerResult(String name, int score) {

    /** Validates the result. */
    public PlayerResult {
        Objects.requireNonNull(name, "Player name cannot be null");
    }
}
