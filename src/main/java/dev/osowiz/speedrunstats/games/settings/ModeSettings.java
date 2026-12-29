package dev.osowiz.speedrunstats.games.settings;

import java.util.Map;
import java.util.Set;

/**
 * Configuration of a single game mode.
 */
public interface ModeSettings {

    String STANDARD_CATEGORY = "standard";

    GameType type();

    /**
     * Identifies the variation of the mode. Empty for a mode without variations.
     */
    String variant();

    /**
     * Settings in a form that can be saved alongside the game results.
     */
    Map<String, String> describe();

    /**
     * The category under which results are saved and ranked, e.g. "standard+elytra" or "bingo:random-5of5".
     */
    default String category(Set<Modifier> modifiers) {
        StringBuilder category = new StringBuilder(type().getKey());
        if (!variant().isEmpty()) {
            category.append(':').append(variant());
        }
        modifiers.stream().sorted().forEach(modifier -> category.append('+').append(modifier.getKey()));
        // categories are used as field names in the database, where dots and dollars have a special meaning
        return category.toString().replace('.', '_').replace('$', '_');
    }
}
