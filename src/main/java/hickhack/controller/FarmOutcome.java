package hickhack.controller;

import hickhack.model.Card;
import hickhack.model.CornCube;
import java.util.List;

/**
 * The result of one farm in one round, as reported by the engine.
 *
 * @param farmColor the farm's color
 * @param played the cards revealed at the farm
 * @param rolls the dice rolls in the order they happened
 * @param gains what each rewarded player received
 */
public record FarmOutcome(
        String farmColor, List<PlayedCard> played, List<Roll> rolls, List<Gain> gains) {

    /** Copies the lists so that the outcome cannot change while it is shown. */
    public FarmOutcome {
        played = List.copyOf(played);
        rolls = List.copyOf(rolls);
        gains = List.copyOf(gains);
    }

    /**
     * A card and the player who played it.
     *
     * @param playerName the player's name
     * @param card the revealed card
     */
    public record PlayedCard(String playerName, Card card) {}

    /**
     * One dice roll.
     *
     * @param playerName the player's name
     * @param cardValue the value of the competing card
     * @param dice the die result, from 1 to 6
     */
    public record Roll(String playerName, int cardValue, int dice) {

        /** Returns the card value plus the die result. */
        public int total() {
            return cardValue + dice;
        }
    }

    /**
     * What one player received from the farm.
     *
     * @param playerName the player's name
     * @param corn the collected corn cubes
     * @param captured the captured cards
     */
    public record Gain(String playerName, List<CornCube> corn, List<Card> captured) {

        /** Copies the lists so that the gain cannot change while it is shown. */
        public Gain {
            corn = List.copyOf(corn);
            captured = List.copyOf(captured);
        }

        /** Returns the points gained, which can be negative. */
        public int points() {
            return corn.stream().mapToInt(CornCube::getPoints).sum()
                    + captured.stream().mapToInt(Card::getValue).sum();
        }
    }
}
