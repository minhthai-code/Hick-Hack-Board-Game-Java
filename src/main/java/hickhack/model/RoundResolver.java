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
}
