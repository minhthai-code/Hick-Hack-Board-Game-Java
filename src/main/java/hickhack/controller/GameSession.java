package hickhack.controller;

import hickhack.model.Card;
import hickhack.model.Farm;
import hickhack.model.Player;
import java.util.List;
import java.util.Map;

/**
 * What the game screen needs from the game engine.
 *
 * <p>The engine owns every rule and every random result. The screen only shows this state and sends
 * the selected cards back.
 */
public interface GameSession {

    /** Returns the 2 to 6 players in turn order. */
    List<Player> players();

    /** Returns the six farms with the corn for the current round. */
    List<Farm> farms();

    /** Returns how many cards each player selects per round. */
    int cardsPerRound();

    /** Returns the current round number, starting at 1. */
    int round();

    /** Returns the number of cards left in the draw deck. */
    int cardsInDeck();

    /** Returns the number of cards in the discard pile. */
    int cardsInDiscardPile();

    /** Returns the number of corn cubes left in the supply. */
    int cornInSupply();

    /**
     * Plays one full round: resolves the farms, updates scores and prepares the next round.
     *
     * @param selections the selected cards of every player
     * @return the outcome of every farm that received a card
     */
    List<FarmOutcome> playRound(Map<Player, List<Card>> selections);

    /** Returns whether the final round has been resolved. */
    boolean isOver();
}
