package hickhack.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

public final class RoundResolver {

    // Stable identifiers for the six farms
    public enum FarmId {
        RED, BLUE, GREEN, YELLOW, PURPLE, ORANGE
    }

    // Cards grouped by their category in one farm
    public record FarmCards(
            List<Map.Entry<Player, Card>> birds,
            List<Map.Entry<Player, Card>> foxes,
            List<Map.Entry<Player, Card>> fleeingBirds
    ) {
        public FarmCards {
            birds = List.copyOf(birds);
            foxes = List.copyOf(foxes);
            fleeingBirds = List.copyOf(fleeingBirds);
        }
    }

    /**
     * Groups the selected cards by farm and card type.
     */
    public Map<FarmId, FarmCards> groupSelectedCards(
            Map<Player, Card> chosenCards) {

        Objects.requireNonNull(chosenCards, "Chosen cards cannot be null");

        Map<FarmId, List<Map.Entry<Player, Card>>> grouped =
                new EnumMap<>(FarmId.class);

        // Group cards by their farm color
        for (Map.Entry<Player, Card> entry : chosenCards.entrySet()) {
            Player player = Objects.requireNonNull(entry.getKey());
            Card card = Objects.requireNonNull(entry.getValue());

            FarmId farm = FarmId.valueOf(
                    card.getColor().toUpperCase(Locale.ROOT));

            grouped.computeIfAbsent(
                    farm, key -> new ArrayList<>()
            ).add(Map.entry(player, card));
        }

        Map<FarmId, FarmCards> result = new LinkedHashMap<>();

        // Process farms in a predictable order
        for (FarmId farm : FarmId.values()) {

            List<Map.Entry<Player, Card>> entries = grouped.get(farm);

            if (entries == null || entries.isEmpty()) {
                continue;
            }

            // Stable player order
            entries.sort(Comparator.comparing(
                    e -> e.getKey().getName()
            ));

            List<Map.Entry<Player, Card>> birds = new ArrayList<>();
            List<Map.Entry<Player, Card>> foxes = new ArrayList<>();
            List<Map.Entry<Player, Card>> fleeingBirds = new ArrayList<>();

            // Classify cards exactly by their type
            for (Map.Entry<Player, Card> entry : entries) {
                switch (entry.getValue().getType()) {
                    case BIRD -> birds.add(entry);
                    case FOX -> foxes.add(entry);
                    case FLEEING_BIRD -> fleeingBirds.add(entry);
                }
            }

            result.put(farm, new FarmCards(
                    birds, foxes, fleeingBirds));
        }

        return Collections.unmodifiableMap(result);
    }

    public record BirdRoll(
            Player player,
            int diceValue,
            int totalValue
    ) {}

    public record BirdResolution(
            Player winner,
            List<BirdRoll> rolls,
            int cornCollected
    ) {
        public BirdResolution {
            rolls = List.copyOf(rolls);
        }
    }

    /**
     * Resolves a farm containing normal birds only.
     * Fox and fleeing-bird interactions are handled separately.
     */
    public BirdResolution resolveBirds(
            FarmCards farmCards,
            Farm farm,
            Die die) {

        Objects.requireNonNull(farmCards);
        Objects.requireNonNull(farm);
        Objects.requireNonNull(die);

        if (!farmCards.foxes().isEmpty()
                || !farmCards.fleeingBirds().isEmpty()) {
            throw new IllegalArgumentException(
                    "Bird-only resolution cannot contain foxes or fleeing birds");
        }

        List<Map.Entry<Player, Card>> contenders =
                new ArrayList<>(farmCards.birds());

        if (contenders.isEmpty()) {
            throw new IllegalArgumentException("No birds to resolve");
        }

        for (Map.Entry<Player, Card> entry : contenders) {
            if (entry.getValue().getType() != Card.Type.BIRD
                    || !entry.getValue().getColor()
                            .equals(farm.getColor())) {
                throw new IllegalArgumentException(
                        "Bird card does not match the farm");
            }
        }

        // Stable dice order, matching the old game's player-name order.
        contenders.sort(Comparator.comparing(
                entry -> entry.getKey().getName()));

        List<BirdRoll> history = new ArrayList<>();

        // One bird wins immediately, without rolling the die.
        while (contenders.size() > 1) {

            int highestTotal = Integer.MIN_VALUE;
            List<Map.Entry<Player, Card>> leaders = new ArrayList<>();

            for (Map.Entry<Player, Card> contender : contenders) {

                int diceValue = die.roll();
                int total = contender.getValue().getValue()
                        + diceValue;

                history.add(new BirdRoll(
                        contender.getKey(), diceValue, total));

                if (total > highestTotal) {
                    highestTotal = total;
                    leaders.clear();
                    leaders.add(contender);
                } else if (total == highestTotal) {
                    leaders.add(contender);
                }
            }

            // Only tied leaders continue to the next dice round.
            contenders = leaders;
        }

        Player winner = contenders.get(0).getKey();

        // Transfer corn exactly once from farm to winner.
        List<CornCube> collected = farm.takeAllCorn();

        for (CornCube cube : collected) {
            winner.addToScore(cube);
        }

        return new BirdResolution(
                winner, history, collected.size());
    }
    /**
     * Distributes corn according to an agreement between Bird players.
     * Every corn cube must be allocated exactly once.
     * No dice are rolled when players reach an agreement.
     */
    public Map<Player, List<CornCube>> resolveBirdsByAgreement(
            FarmCards farmCards,
            Farm farm,
            Map<Player, List<CornCube>> agreedShares) {

        Objects.requireNonNull(farmCards);
        Objects.requireNonNull(farm);
        Objects.requireNonNull(agreedShares);

        if (farmCards.birds().size() < 2
                || !farmCards.foxes().isEmpty()
                || !farmCards.fleeingBirds().isEmpty()) {
            throw new IllegalArgumentException(
                    "Agreement requires multiple normal Birds only");
        }

        Map<Player, List<CornCube>> shares = new LinkedHashMap<>();

        // Verify that all participants are eligible Birds.
        for (Map.Entry<Player, Card> entry : farmCards.birds()) {
            Player player = entry.getKey();
            Card card = entry.getValue();

            if (card.getType() != Card.Type.BIRD
                    || !card.getColor().equals(farm.getColor())) {
                throw new IllegalArgumentException(
                        "Bird card does not match the farm");
            }

            if (!agreedShares.containsKey(player)) {
                throw new IllegalArgumentException(
                        "Missing agreement for a Bird player");
            }

            shares.put(
                    player,
                    List.copyOf(Objects.requireNonNull(
                            agreedShares.get(player)))
            );
        }

        if (shares.size() != agreedShares.size()) {
            throw new IllegalArgumentException(
                    "Agreement contains an unknown player");
        }

        // Check the actual corn cubes, not just their quantities.
        Map<CornCube, Integer> available =
                new java.util.IdentityHashMap<>();

        for (CornCube cube : farm.getCornCubes()) {
            available.merge(cube, 1, Integer::sum);
        }

        for (List<CornCube> allocation : shares.values()) {
            for (CornCube cube : allocation) {
                int remaining = available.getOrDefault(cube, 0);

                if (remaining == 0) {
                    throw new IllegalArgumentException(
                            "Corn is duplicated or not in this farm");
                }

                available.put(cube, remaining - 1);
            }
        }

        if (available.values().stream().anyMatch(n -> n != 0)) {
            throw new IllegalArgumentException(
                    "Agreement must distribute all available corn");
        }

        // Mutate game state only after validation succeeds.
        farm.takeAllCorn();

        for (Map.Entry<Player, List<CornCube>> entry
                : shares.entrySet()) {
            for (CornCube cube : entry.getValue()) {
                entry.getKey().addToScore(cube);
            }
        }

        return Collections.unmodifiableMap(shares);
    }
}
